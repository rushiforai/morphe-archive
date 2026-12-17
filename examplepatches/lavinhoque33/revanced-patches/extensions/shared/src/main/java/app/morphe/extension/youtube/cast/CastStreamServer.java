/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5484
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.cast;

import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.Socket;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.concurrent.ConcurrentHashMap;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.cast.LocalHttpServer;

/**
 * Serves media to the Cast device over HTTP, with byte ranges and CORS.
 * <p>
 * Nothing is stored: every range the receiver asks for is fetched from YouTube when it is asked for,
 * so playback starts at once and seeking only fetches what is played.
 * <p>
 * The receiver needs ranges for single files, as it reads the index at the start or the end of the file,
 * and CORS for DASH, as its player fetches the segments with scripts from another origin.
 */
final class CastStreamServer implements Closeable {

    /**
     * Bytes of a resource, written for a range.
     */
    interface Source {
        long length() throws IOException;

        String contentType();

        void write(OutputStream output, long start, long count) throws IOException;
    }

    static final String MANIFEST_PATH = "manifest.mpd";
    static final String MP4_PATH = "media.mp4";
    static final String FILE_PATH = "file.mp4";
    private static final String STREAM_PATH_PREFIX = "stream/";
    private static final String CAPTIONS_PATH_PREFIX = "captions/";
    private static final String VTT_CONTENT_TYPE = "text/vtt";
    private static final byte[] VTT_SIGNATURE = "WEBVTT".getBytes(StandardCharsets.US_ASCII);
    private static final int UPSTREAM_TIMEOUT_MILLISECONDS = 20_000;
    private static final int BUFFER_SIZE = 64 * 1024;
    private static final long[] UNSATISFIABLE = {};
    private static final Pattern BYTE_RANGE = Pattern.compile("([0-9]*)-([0-9]*)");
    private static final Pattern CONTENT_RANGE = Pattern.compile("bytes ([0-9]+)-([0-9]+)/(?:[0-9]+|\\*)");
    /**
     * Largest range asked from YouTube at once, so a receiver that stops reading costs little.
     */
    private static final long UPSTREAM_CHUNK_BYTES = 4L * 1024 * 1024;

    static String streamPath(int itag) {
        return STREAM_PATH_PREFIX + itag;
    }

    static String captionsPath(int index) {
        return CAPTIONS_PATH_PREFIX + index + ".vtt";
    }

    private final Map<String, Source> sources = new ConcurrentHashMap<>();
    private final LocalHttpServer server;

    /**
     * Serves only on the network of the Cast device, and only to it.
     */
    CastStreamServer(InetAddress castDevice) throws IOException {
        server = new LocalHttpServer(castDevice, castDevice, "Morphe cast server", this::serve);
    }

    void put(String path, Source source) {
        sources.put(path, source);
    }

    /**
     * Stops serving the media of the previous video. Requests that already started end normally.
     */
    void clear() {
        sources.clear();
    }

    String getUrl(String path) {
        return server.getUrl(path);
    }

    private void serve(LocalHttpServer.Request request, Socket socket, OutputStream output) throws IOException {
        final String method = request.method();
        if (method.equals("OPTIONS")) {
            writeHead(output, "204 No Content", null, 0, null);
            return;
        }
        @Nullable Source source = sources.get(request.path());
        if (source == null) {
            writeHead(output, LocalHttpServer.STATUS_NOT_FOUND, null, 0, null);
            return;
        }
        final boolean head = method.equals("HEAD");
        if (!head && !method.equals("GET")) {
            writeHead(output, "405 Method Not Allowed", null, 0, null);
            return;
        }

        final long length;
        try {
            length = source.length();
        } catch (IOException ex) {
            Logger.printInfo(() -> "Could not fetch cast resource: " + request.path(), ex);
            writeHead(output, "502 Bad Gateway", null, 0, null, "Cache-Control: no-store");
            return;
        }

        @Nullable long[] bounds = parseRange(request.range(), length);
        Logger.printDebug(() -> "Cast request: " + request.path() + " " + request.range());
        if (bounds == UNSATISFIABLE) {
            writeHead(output, "416 Range Not Satisfiable", null, 0, "bytes */" + length);
            return;
        }
        final long start = bounds == null ? 0 : bounds[0];
        final long count = bounds == null ? length : bounds[1] - start + 1;
        if (bounds == null) {
            writeHead(output, LocalHttpServer.STATUS_OK, source.contentType(), count, null);
        } else {
            writeHead(output, "206 Partial Content", source.contentType(), count,
                    "bytes " + start + "-" + bounds[1] + "/" + length);
        }
        if (!head && count > 0) source.write(output, start, count);
    }

    private static void writeHead(OutputStream output, String status, @Nullable String contentType,
                                  long contentLength, @Nullable String contentRange, String... extra)
            throws IOException {
        List<String> headers = new ArrayList<>(Arrays.asList(
                "Content-Length: " + contentLength,
                "Accept-Ranges: bytes",
                "Access-Control-Allow-Origin: *",
                "Access-Control-Allow-Headers: Range",
                "Access-Control-Allow-Methods: GET, HEAD, OPTIONS",
                "Access-Control-Expose-Headers: Content-Range, Content-Length"));
        if (contentType != null) {
            headers.add("Content-Type: " + contentType);
        }
        if (contentRange != null) {
            headers.add("Content-Range: " + contentRange);
        }
        headers.addAll(Arrays.asList(extra));
        LocalHttpServer.writeHead(output, status, headers.toArray(new String[0]));
    }

    /**
     * @return First and last byte, an empty array for an unsatisfiable range, or null to ignore the header.
     */
    @Nullable
    static long[] parseRange(@Nullable String header, long length) {
        if (header == null || !header.regionMatches(true, 0, "bytes=", 0, "bytes=".length())) return null;

        // Multiple byte ranges would need a multipart response. Ignore such requests rather than
        // silently answering only the first part.
        Matcher range = BYTE_RANGE.matcher(header.substring("bytes=".length()).trim());
        if (!range.matches()) return null;
        String first = range.group(1);
        String last = range.group(2);
        if (first.isEmpty() && last.isEmpty()) return null;

        if (first.isEmpty()) {
            long suffix = parseOffset(last);
            return length == 0 || suffix == 0 ? UNSATISFIABLE
                    : new long[]{Math.max(0, length - suffix), length - 1};
        }
        long start = parseOffset(first);
        long end = last.isEmpty() ? length - 1 : Math.min(parseOffset(last), length - 1);
        return start <= end ? new long[]{start, end} : UNSATISFIABLE;
    }

    private static long parseOffset(String digits) {
        try {
            return Long.parseLong(digits);
        } catch (NumberFormatException ex) {
            // The range syntax already guarantees unsigned digits. Values beyond long fit only
            // as a suffix or upper bound, in which case they cover all remaining bytes.
            return Long.MAX_VALUE;
        }
    }

    @Override
    public void close() throws IOException {
        server.close();
    }

    /**
     * Fixed bytes, such as the manifest.
     */
    static Source bytes(byte[] data, String contentType) {
        return new Source() {
            @Override
            public long length() {
                return data.length;
            }

            @Override
            public String contentType() {
                return contentType;
            }

            @Override
            public void write(OutputStream output, long start, long count) throws IOException {
                output.write(data, (int) start, (int) count);
            }
        };
    }

    static Source file(File file, String contentType) {
        return new Source() {
            @Override
            public long length() {
                return file.length();
            }

            @Override
            public String contentType() {
                return contentType;
            }

            @Override
            public void write(OutputStream output, long start, long count) throws IOException {
                try (RandomAccessFile input = new RandomAccessFile(file, "r")) {
                    input.seek(start);
                    byte[] buffer = new byte[BUFFER_SIZE];
                    long remaining = count;
                    while (remaining > 0) {
                        final int read = input.read(buffer, 0, (int) Math.min(buffer.length, remaining));
                        if (read < 0) {
                            throw new EOFException("Cast file ended during range transfer");
                        }
                        output.write(buffer, 0, read);
                        remaining -= read;
                    }
                }
            }
        };
    }

    /**
     * A YouTube stream, passed through.
     */
    static Source stream(CastStreams.Stream stream, String userAgent) {
        return new Source() {
            @Override
            public long length() {
                return stream.contentLength;
            }

            @Override
            public String contentType() {
                return stream.mimeType;
            }

            @Override
            public void write(OutputStream output, long start, long count) throws IOException {
                copyUpstream(stream.url, userAgent, start, count, output, null);
            }
        };
    }

    /**
     * YouTube captions as WebVTT. Only a successful response is stored, so a receiver can retry a failed fetch.
     */
    static Source captions(String url, String userAgent) {
        return new Source() {
            @Nullable
            private byte[] data;

            private synchronized byte[] data() throws IOException {
                if (data == null) {
                    data = fetchCaptions(url, userAgent);
                }
                return data;
            }

            @Override
            public long length() throws IOException {
                return data().length;
            }

            @Override
            public String contentType() {
                return VTT_CONTENT_TYPE;
            }

            @Override
            public void write(OutputStream output, long start, long count) throws IOException {
                output.write(data(), (int) start, (int) count);
            }
        };
    }

    private static byte[] fetchCaptions(String url, String userAgent) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(webVttUrl(url)).openConnection();
        try {
            connection.setConnectTimeout(UPSTREAM_TIMEOUT_MILLISECONDS);
            connection.setReadTimeout(UPSTREAM_TIMEOUT_MILLISECONDS);
            connection.setRequestProperty("User-Agent", userAgent);
            connection.setRequestProperty("Accept-Encoding", "identity");
            final int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new IOException("Captions request failed with HTTP " + code);
            }
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream data = new ByteArrayOutputStream();
                byte[] buffer = new byte[BUFFER_SIZE];
                int read;
                while ((read = input.read(buffer)) > 0) {
                    data.write(buffer, 0, read);
                }
                long contentLength = connection.getContentLengthLong();
                if (contentLength >= 0 && data.size() != contentLength) throw new EOFException("Truncated captions");
                byte[] captions = data.toByteArray();
                if (!hasWebVttHeader(captions)) throw new IOException("Captions response was not WebVTT");
                return captions;
            }
        } finally {
            connection.disconnect();
        }
    }

    private static boolean hasWebVttHeader(byte[] data) {
        int start = data.length >= 3 && data[0] == (byte) 0xEF && data[1] == (byte) 0xBB
                && data[2] == (byte) 0xBF ? 3 : 0;
        int end = start + VTT_SIGNATURE.length;
        if (data.length <= end) return false;
        for (int index = 0; index < VTT_SIGNATURE.length; index++) {
            if (data[start + index] != VTT_SIGNATURE[index]) return false;
        }
        byte delimiter = data[end];
        return delimiter == '\r' || delimiter == '\n' || delimiter == ' ' || delimiter == '\t';
    }

    private static String webVttUrl(String url) {
        int queryStart = url.indexOf('?');
        if (queryStart < 0) return url + "?fmt=vtt";

        StringBuilder result = new StringBuilder(url.length() + 8)
                .append(url, 0, queryStart + 1);
        for (int start = queryStart + 1; start < url.length();) {
            int end = url.indexOf('&', start);
            if (end < 0) end = url.length();
            if (end > start && !url.startsWith("fmt=", start)) {
                result.append(url, start, end).append('&');
            }
            start = end + 1;
        }
        return result.append("fmt=vtt").toString();
    }

    interface Patcher {
        /**
         * Changes bytes before they are written.
         *
         * @param position Offset of {@code buffer[0]} in the upstream resource.
         */
        void patch(byte[] buffer, int length, long position);
    }

    /**
     * Copies a range of a YouTube stream, in chunks.
     */
    static void copyUpstream(String url, String userAgent, long start, long count, OutputStream output,
                             @Nullable Patcher patcher) throws IOException {
        if (count == 0) return;
        byte[] buffer = new byte[(int) Math.min(BUFFER_SIZE, count)];
        long position = start;
        final long end = start + count;
        while (position < end) {
            final long chunkEnd = position + Math.min(end - position, UPSTREAM_CHUNK_BYTES);
            HttpURLConnection connection = openUpstream(url, userAgent, position, chunkEnd - 1);
            try (InputStream input = connection.getInputStream()) {
                int read;
                while (position < chunkEnd
                        && (read = input.read(buffer, 0, (int) Math.min(buffer.length, chunkEnd - position))) > 0) {
                    if (patcher != null) {
                        patcher.patch(buffer, read, position);
                    }
                    output.write(buffer, 0, read);
                    position += read;
                }
                if (position != chunkEnd) throw new EOFException("Short upstream range at " + position);
            } finally {
                connection.disconnect();
            }
        }
    }

    static byte[] readUpstream(String url, String userAgent, long start, long end) throws IOException {
        HttpURLConnection connection = openUpstream(url, userAgent, start, end);
        try (InputStream input = connection.getInputStream()) {
            byte[] data = new byte[(int) (end - start + 1)];
            int offset = 0;
            int read;
            while (offset < data.length && (read = input.read(data, offset, data.length - offset)) > 0) {
                offset += read;
            }
            if (offset != data.length) {
                throw new IOException("Short read from stream: " + offset + " of " + data.length);
            }
            return data;
        } finally {
            connection.disconnect();
        }
    }

    private static HttpURLConnection openUpstream(String url, String userAgent, long start, long end)
            throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(UPSTREAM_TIMEOUT_MILLISECONDS);
        connection.setReadTimeout(UPSTREAM_TIMEOUT_MILLISECONDS);
        connection.setRequestProperty("User-Agent", userAgent);
        connection.setRequestProperty("Accept-Encoding", "identity");
        connection.setRequestProperty("Range", "bytes=" + start + "-" + end);
        boolean accepted = false;
        try {
            final int code = connection.getResponseCode();
            // A full response is useful only at the start of a resource.
            if (code == HttpURLConnection.HTTP_PARTIAL) {
                String header = connection.getHeaderField("Content-Range");
                Matcher range = CONTENT_RANGE.matcher(header == null ? "" : header);
                if (!range.matches() || parseOffset(range.group(1)) != start || parseOffset(range.group(2)) < end) {
                    throw new IOException("Upstream returned the wrong byte range");
                }
            } else if (code != HttpURLConnection.HTTP_OK || start != 0) {
                throw new IOException("Stream request failed with HTTP " + code);
            }
            accepted = true;
            return connection;
        } finally {
            if (!accepted) connection.disconnect();
        }
    }
}
