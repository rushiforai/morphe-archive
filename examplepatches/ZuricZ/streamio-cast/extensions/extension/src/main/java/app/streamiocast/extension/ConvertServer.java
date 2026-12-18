package app.streamiocast.extension;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Streams a video with its audio converted for a Chromecast, the way desktop Stremio casts:
 * one ffmpeg run per request, the video copied, the first audio track as stereo AAC, out as one
 * Matroska stream (no index needed, so it works for torrents). Seeking is a new request with a
 * new start time.
 *
 * <p>{@code GET /convert?k=<key>&u=<source url>&t=<start, s>}: the stream. ffmpeg starts it at the
 * keyframe before {@code t}, so its time 0 is that keyframe: {@code GET /start} with the same
 * parameters answers with that time in seconds, for the position and the subtitles.
 * {@code GET /subtitles?k=<key>&u=<Stremio server subtitle url>&shift=<ms>}: a WebVTT subtitle from
 * Stremio's server on the phone, moved that much earlier to match a converted stream's time
 * (Stremio's server takes only positive shifts, and its receiver needs the cues in order).
 * {@code GET /ping}: "ok".
 * Only http and https sources, and only with the key, which the patch keeps in the app's files.
 *
 * <p>No Android classes here, so it runs in unit tests.
 */
final class ConvertServer {
    static final int PORT = 11471;
    /** The only server {@code /subtitles} fetches from: Stremio's, on the phone. */
    static final String SUBTITLE_SOURCE = "http://127.0.0.1:" + MediaUrls.STREMIO_SERVER_PORT + "/";
    /**
     * Conversions at the same time, the oldest stopped first: the TV's stream, a check from the
     * phone, and a second connection a player may open for a moment.
     */
    private static final int MAX_RUNNING = 3;
    private static final long MAX_LOG_BYTES = 256 * 1024;
    /** Requests handled at the same time; more are closed at once. */
    private static final int MAX_CLIENTS = 16;
    /** How long the keyframe lookup may take: a torrent with no peers would keep ffmpeg waiting. */
    private static final long KEYFRAME_TIMEOUT_MS = 60_000;

    private final String ffmpeg;
    private final File log;
    private final Supplier<String> key;
    private final Deque<Process> running = new ArrayDeque<>();
    /** Keyframe lookups, stopped with the server. */
    private final java.util.Set<Process> lookups = new java.util.HashSet<>();
    private final java.util.concurrent.Semaphore clients = new java.util.concurrent.Semaphore(MAX_CLIENTS);
    private volatile ServerSocket socket;

    ConvertServer(String ffmpeg, File log, Supplier<String> key) {
        this.ffmpeg = ffmpeg;
        this.log = log;
        this.key = key;
    }

    /** Listens on all interfaces, as the Chromecast connects over Wi-Fi. Returns the port. */
    int start(int port) throws IOException {
        ServerSocket server = new ServerSocket();
        server.setReuseAddress(true);
        server.bind(new InetSocketAddress(port));
        socket = server;
        Thread accept = new Thread(() -> {
            while (!server.isClosed()) {
                try {
                    Socket client = server.accept();
                    if (!clients.tryAcquire()) {
                        client.close();
                        continue;
                    }
                    Thread handler = new Thread(() -> {
                        try {
                            handle(client);
                        } finally {
                            clients.release();
                        }
                    }, "streamiocast-convert");
                    handler.setDaemon(true);
                    handler.start();
                } catch (IOException e) {
                    if (!server.isClosed()) logLine("accept failed: " + e);
                }
            }
        }, "streamiocast-convert-accept");
        accept.setDaemon(true);
        accept.start();
        return server.getLocalPort();
    }

    void stop() {
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {
        }
        synchronized (running) {
            for (Process process : running) process.destroy();
            running.clear();
            for (Process process : lookups) process.destroy();
            lookups.clear();
        }
    }

    /** The ffmpeg arguments for a conversion: the same as desktop Stremio's for a Chromecast. */
    static List<String> arguments(String ffmpeg, String source, double startSec) {
        List<String> args = new ArrayList<>();
        args.add(ffmpeg);
        args.add("-hide_banner");
        args.add("-nostdin");
        args.add("-loglevel");
        args.add("error");
        args.add("-protocol_whitelist");
        args.add("http,https,tcp,tls");
        addReconnect(args);
        if (startSec > 0) {
            args.add("-ss");
            args.add(String.format(java.util.Locale.ROOT, "%.3f", startSec));
        }
        args.add("-i");
        args.add(source);
        args.add("-map");
        args.add("0:v:0");
        args.add("-map");
        args.add("0:a:0");
        args.add("-c:v");
        args.add("copy");
        args.add("-c:a");
        args.add("aac");
        args.add("-ac");
        args.add("2");
        args.add("-b:a");
        args.add("192k");
        args.add("-sn");
        args.add("-dn");
        args.add("-map_metadata");
        args.add("-1");
        args.add("-map_chapters");
        args.add("-1");
        args.add("-avoid_negative_ts");
        args.add("make_zero");
        args.add("-f");
        args.add("matroska");
        args.add("pipe:1");
        return args;
    }

    /**
     * A dropped connection to the source (a debrid server closing an idle one during a pause) is
     * opened again where it was, instead of ending the stream.
     */
    private static void addReconnect(List<String> args) {
        args.add("-reconnect");
        args.add("1");
        args.add("-reconnect_streamed");
        args.add("1");
        args.add("-reconnect_on_network_error");
        args.add("1");
        args.add("-reconnect_delay_max");
        args.add("10");
    }

    /** ffmpeg's arguments to read the first video packet after the same seek as {@link #arguments}. */
    static List<String> keyframeArguments(String ffmpeg, String source, double startSec) {
        List<String> args = new ArrayList<>();
        args.add(ffmpeg);
        args.add("-hide_banner");
        args.add("-nostdin");
        args.add("-protocol_whitelist");
        args.add("http,https,tcp,tls");
        addReconnect(args);
        // The same time base as the conversion's -ss, which counts from the file's start time.
        args.add("-copyts");
        args.add("-start_at_zero");
        args.add("-ss");
        args.add(String.format(java.util.Locale.ROOT, "%.3f", startSec));
        args.add("-i");
        args.add(source);
        args.add("-map");
        args.add("0:v:0");
        args.add("-c");
        args.add("copy");
        args.add("-frames:v");
        args.add("1");
        args.add("-debug_ts");
        args.add("-f");
        args.add("null");
        args.add("-");
        return args;
    }

    /** The time of the first video packet in a line of ffmpeg's {@code -debug_ts} output, or null. */
    static Double packetTime(String line) {
        if (!line.contains("demuxer") || !line.contains("type:video")) return null;
        int at = line.indexOf("pkt_pts_time:");
        if (at < 0) return null;
        int from = at + "pkt_pts_time:".length();
        int to = from;
        while (to < line.length() && line.charAt(to) != ' ') to++;
        try {
            return Double.parseDouble(line.substring(from, to));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Where ffmpeg starts the conversion for this start time: the keyframe at or before it. */
    private Double keyframeBefore(String source, double startSec) throws IOException {
        ProcessBuilder builder = new ProcessBuilder(keyframeArguments(ffmpeg, source, startSec));
        builder.redirectErrorStream(true);
        Process process = builder.start();
        Thread watchdog = new Thread(() -> {
            try {
                if (!process.waitFor(KEYFRAME_TIMEOUT_MS, java.util.concurrent.TimeUnit.MILLISECONDS)) process.destroy();
            } catch (InterruptedException e) {
                process.destroy();
            }
        }, "streamiocast-keyframe-timeout");
        watchdog.setDaemon(true);
        watchdog.start();
        synchronized (running) {
            lookups.add(process);
        }
        Double time = null;
        try (java.io.BufferedReader in = new java.io.BufferedReader(
                new java.io.InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            for (String line; time == null && (line = in.readLine()) != null; ) time = packetTime(line);
        } finally {
            process.destroy();
            synchronized (running) {
                lookups.remove(process);
            }
        }
        if (time == null) logLine(String.format(java.util.Locale.ROOT, "no keyframe at %.1f s: %s", startSec, hostOf(source)));
        return time;
    }

    private void handle(Socket client) {
        try (Socket s = client) {
            s.setSoTimeout(15_000);
            String head = readHead(s.getInputStream());
            if (head == null) return;
            String[] line = head.substring(0, Math.max(0, head.indexOf("\r\n"))).split(" ");
            if (line.length < 2) return;
            String method = line[0];
            String target = line[1];
            OutputStream out = s.getOutputStream();
            String path = target.contains("?") ? target.substring(0, target.indexOf('?')) : target;
            Map<String, String> query = parseQuery(target.contains("?") ? target.substring(target.indexOf('?') + 1) : "");
            if (method.equals("OPTIONS")) {
                // A browser's CORS preflight (the receiver's page is on the internet, the phone on the
                // local network): allowed, as Stremio's own server does.
                String headers = header(head, "access-control-request-headers");
                out.write(("HTTP/1.1 204 No Content\r\nAccess-Control-Allow-Origin: *\r\n"
                        + "Access-Control-Allow-Methods: GET, HEAD, OPTIONS\r\n"
                        + "Access-Control-Allow-Headers: " + (headers != null ? headers : "Range") + "\r\n"
                        + "Access-Control-Allow-Private-Network: true\r\n"
                        + "Access-Control-Max-Age: 1728000\r\nContent-Length: 0\r\nConnection: close\r\n\r\n")
                        .getBytes(StandardCharsets.US_ASCII));
                return;
            }
            if (!method.equals("GET") && !method.equals("HEAD")) {
                respond(out, "405 Method Not Allowed", "text/plain", "GET only");
                return;
            }
            if (path.equals("/ping")) {
                respond(out, "200 OK", "text/plain", "ok");
                return;
            }
            if (!path.equals("/convert") && !path.equals("/start") && !path.equals("/subtitles")) {
                respond(out, "404 Not Found", "text/plain", "not found");
                return;
            }
            String expected = key.get();
            String given = query.get("k");
            if (expected == null || given == null || !MessageDigest.isEqual(
                    expected.getBytes(StandardCharsets.UTF_8), given.getBytes(StandardCharsets.UTF_8))) {
                respond(out, "403 Forbidden", "text/plain", "wrong key");
                return;
            }
            String source = query.get("u");
            if (path.equals("/subtitles")) {
                subtitles(out, source, query.get("shift"));
                return;
            }
            if (source == null || !(source.startsWith("http://") || source.startsWith("https://"))) {
                respond(out, "400 Bad Request", "text/plain", "u must be an http or https link");
                return;
            }
            double start = 0;
            try {
                if (query.containsKey("t")) start = Math.max(0, Double.parseDouble(query.get("t")));
            } catch (NumberFormatException e) {
                respond(out, "400 Bad Request", "text/plain", "t must be a number");
                return;
            }
            if (path.equals("/start")) {
                Double keyframe = start > 0 ? keyframeBefore(source, start) : Double.valueOf(0);
                if (keyframe == null) respond(out, "502 Bad Gateway", "text/plain", "no video at that time");
                else respond(out, "200 OK", "text/plain", String.format(java.util.Locale.ROOT, "%.3f", keyframe));
                return;
            }
            String range = header(head, "range");
            if (range != null && !range.trim().matches("bytes=0-\\d*")) {
                // A live conversion has no byte positions: only the whole stream, from its start.
                out.write(("HTTP/1.1 416 Range Not Satisfiable\r\nContent-Range: bytes */*\r\n"
                        + "Access-Control-Allow-Origin: *\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
                return;
            }
            String headers = "HTTP/1.1 200 OK\r\n"
                    + "Content-Type: video/x-matroska\r\n"
                    + "Accept-Ranges: none\r\n"
                    + "Cache-Control: no-cache\r\n"
                    + "Access-Control-Allow-Origin: *\r\n"
                    + "Connection: close\r\n\r\n";
            if (method.equals("HEAD")) {
                out.write(headers.getBytes(StandardCharsets.US_ASCII));
                return;
            }
            s.setSoTimeout(0);
            convert(source, start, headers, out);
        } catch (IOException | RuntimeException e) {
            // The player closed the connection, or the request was cut off.
        }
    }

    private void convert(String source, double start, String headers, OutputStream out) throws IOException {
        trimLog();
        logLine(String.format(java.util.Locale.ROOT, "start at %.1f s: %s", start, hostOf(source)));
        ProcessBuilder builder = new ProcessBuilder(arguments(ffmpeg, source, start));
        Process process = builder.start();
        logErrors(process, source);
        synchronized (running) {
            running.addLast(process);
            while (running.size() > MAX_RUNNING) running.removeFirst().destroy();
        }
        long sent = 0;
        try (InputStream in = process.getInputStream()) {
            out.write(headers.getBytes(StandardCharsets.US_ASCII));
            byte[] buffer = new byte[64 * 1024];
            for (int read; (read = in.read(buffer)) >= 0; ) {
                out.write(buffer, 0, read);
                sent += read;
            }
            out.flush();
        } finally {
            process.destroy();
            synchronized (running) {
                running.remove(process);
            }
            Integer exit = null;
            try {
                if (process.waitFor(2, java.util.concurrent.TimeUnit.SECONDS)) exit = process.exitValue();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            logLine(String.format(java.util.Locale.ROOT, "end: %.1f MB sent, ffmpeg %s",
                    sent / 1e6, exit == null ? "stopped" : "exit " + exit));
        }
    }

    private void subtitles(OutputStream out, String source, String shift) throws IOException {
        long shiftMs;
        try {
            shiftMs = shift == null ? 0 : Long.parseLong(shift);
        } catch (NumberFormatException e) {
            respond(out, "400 Bad Request", "text/plain", "shift must be a number");
            return;
        }
        if (source == null || !source.startsWith(SUBTITLE_SOURCE)) {
            respond(out, "400 Bad Request", "text/plain", "u must be a link to Stremio's server");
            return;
        }
        java.net.HttpURLConnection c = (java.net.HttpURLConnection) new java.net.URL(source).openConnection();
        try {
            c.setConnectTimeout(5000);
            c.setReadTimeout(30_000);
            if (c.getResponseCode() != 200) {
                respond(out, "502 Bad Gateway", "text/plain", "Stremio's server answered " + c.getResponseCode());
                return;
            }
            String vtt;
            try (InputStream in = c.getInputStream()) {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                byte[] buffer = new byte[16 * 1024];
                for (int read; (read = in.read(buffer)) >= 0; ) {
                    bytes.write(buffer, 0, read);
                    if (bytes.size() > 8 * 1024 * 1024) break;
                }
                vtt = bytes.toString("UTF-8");
            }
            respond(out, "200 OK", "text/vtt; charset=utf-8", shiftVtt(vtt, shiftMs));
        } finally {
            c.disconnect();
        }
    }

    /** The subtitle moved {@code shiftMs} earlier (see {@link Vtt#shift}). */
    static String shiftVtt(String vtt, long shiftMs) {
        return Vtt.format(Vtt.shift(Vtt.parse(vtt), shiftMs));
    }

    /**
     * ffmpeg's messages go to the log with links cut to their host: ffmpeg names its input, and the
     * link of a debrid stream holds the user's token.
     */
    private void logErrors(Process process, String source) {
        Thread reader = new Thread(() -> {
            try (java.io.BufferedReader in = new java.io.BufferedReader(
                    new java.io.InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8))) {
                for (String line; (line = in.readLine()) != null; ) logLine("ffmpeg: " + redact(line, source));
            } catch (IOException ignored) {
            }
        }, "streamiocast-convert-log");
        reader.setDaemon(true);
        reader.start();
    }

    private static final java.util.regex.Pattern LINK = java.util.regex.Pattern.compile(
            "(https?)://(?:[^/\\s'\"@]*@)?([^/\\s'\"]+)[^\\s'\"]*");

    /** The line with the source and every other link replaced by its scheme and host. */
    static String redact(String line, String source) {
        if (source != null && !source.isEmpty()) line = line.replace(source, "<" + hostOf(source) + ">");
        return LINK.matcher(line).replaceAll("$1://$2/…");
    }

    private static void respond(OutputStream out, String status, String type, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        out.write(("HTTP/1.1 " + status + "\r\nContent-Type: " + type + "\r\nContent-Length: " + bytes.length
                + "\r\nAccess-Control-Allow-Origin: *\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
        out.write(bytes);
        out.flush();
    }

    /** The request line and headers, or null if the client sent none. */
    private static String readHead(InputStream in) throws IOException {
        ByteArrayOutputStream head = new ByteArrayOutputStream();
        int last4 = 0;
        while (head.size() < 16 * 1024) {
            int b = in.read();
            if (b < 0) return null;
            head.write(b);
            last4 = (last4 << 8) | b;
            if (last4 == 0x0D0A0D0A) return head.toString("ISO-8859-1");
        }
        return null;
    }

    private static String header(String head, String name) {
        for (String line : head.split("\r\n")) {
            int colon = line.indexOf(':');
            if (colon > 0 && line.substring(0, colon).trim().equalsIgnoreCase(name)) return line.substring(colon + 1).trim();
        }
        return null;
    }

    static Map<String, String> parseQuery(String query) {
        Map<String, String> values = new HashMap<>();
        for (String part : query.split("&")) {
            if (part.isEmpty()) continue;
            int eq = part.indexOf('=');
            try {
                String name = URLDecoder.decode(eq < 0 ? part : part.substring(0, eq), "UTF-8");
                String value = eq < 0 ? "" : URLDecoder.decode(part.substring(eq + 1), "UTF-8");
                values.put(name, value);
            } catch (UnsupportedEncodingException | IllegalArgumentException e) {
                // Skipped.
            }
        }
        return values;
    }

    /** Only the host goes to the log: the link of a debrid stream holds the user's token. */
    private static String hostOf(String url) {
        try {
            return new java.net.URI(url).getHost();
        } catch (Exception e) {
            return "?";
        }
    }

    private synchronized void trimLog() {
        if (log.length() > MAX_LOG_BYTES) {
            //noinspection ResultOfMethodCallIgnored
            log.delete();
        }
    }

    private synchronized void logLine(String line) {
        try (java.io.FileOutputStream out = new java.io.FileOutputStream(log, true)) {
            out.write(("[streamiocast] " + line + "\n").getBytes(StandardCharsets.UTF_8));
        } catch (IOException ignored) {
        }
    }
}
