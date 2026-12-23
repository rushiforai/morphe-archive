import io.github.jordanwoodson.extension.shared.LurkHttp;
import java.io.*;
import java.lang.reflect.Array;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.BooleanSupplier;
import java.util.zip.GZIPOutputStream;

/**
 * Lurk's own HTTP client (LurkHttp) and the Twitch request paths on it, against a local server. "cookies" is the
 * privacy check: with a recording CookieHandler as the process default, as Twitch installs one, none of Lurk's
 * request paths reads or writes it, while the platform's HttpURLConnection does.
 */
public final class TwitchHttpProbe {
    static final String ROOT = "io.github.jordanwoodson.extension.shared.twitch.";
    static void check(boolean ok, String why) { if (!ok) throw new AssertionError(why); }
    static Object call(String type, String name, Class<?>[] types, Object... args) throws Exception {
        Method m = Class.forName(ROOT + type).getDeclaredMethod(name, types); m.setAccessible(true);
        try { return m.invoke(null, args); } catch (InvocationTargetException e) { throw (Exception) e.getCause(); }
    }

    /** A default CookieHandler that hands out a cookie for every address and writes down every call. */
    static final class Recorder extends CookieHandler {
        final List<String> gets = Collections.synchronizedList(new ArrayList<>()), puts = Collections.synchronizedList(new ArrayList<>());
        @Override public Map<String, List<String>> get(URI uri, Map<String, List<String>> headers) {
            gets.add(uri.toString()); return Map.of("Cookie", List.of("session=secret"));
        }
        @Override public void put(URI uri, Map<String, List<String>> headers) { puts.add(uri.toString()); }
    }

    /** A raw HTTP/1.1 server: every request's head and body are kept, and the handler writes the answer's bytes. */
    static final class Server implements Closeable {
        interface Handler { void handle(String head, byte[] body, OutputStream out, Socket socket) throws Exception; }
        final ServerSocket listener = new ServerSocket(0, 50, InetAddress.getLoopbackAddress());
        final List<String> heads = Collections.synchronizedList(new ArrayList<>());
        final List<String> bodies = Collections.synchronizedList(new ArrayList<>());
        final AtomicInteger connections = new AtomicInteger();
        volatile Handler handler;
        private final Thread accept;
        Server() throws IOException {
            accept = new Thread(() -> {
                while (!listener.isClosed()) {
                    try { Socket socket = listener.accept(); connections.incrementAndGet();
                        Thread serve = new Thread(() -> serve(socket)); serve.setDaemon(true); serve.start();
                    } catch (IOException e) { return; }
                }
            }); accept.setDaemon(true); accept.start();
        }
        int port() { return listener.getLocalPort(); }
        void serve(Socket socket) {
            try (Socket s = socket) {
                InputStream in = new BufferedInputStream(s.getInputStream());
                while (true) {
                    String head = head(in); if (head == null) return;
                    int length = 0;
                    for (String line : head.split("\r\n")) if (line.toLowerCase(Locale.ROOT).startsWith("content-length:")) length = Integer.parseInt(line.substring(15).trim());
                    byte[] body = in.readNBytes(length);
                    heads.add(head); bodies.add(new String(body, StandardCharsets.UTF_8));
                    handler.handle(head, body, s.getOutputStream(), s);
                    if (s.isClosed()) return;
                }
            } catch (Exception ignored) { }
        }
        static String head(InputStream in) throws IOException {
            ByteArrayOutputStream b = new ByteArrayOutputStream(); int m = 0;
            while (m < 4) { int c = in.read(); if (c < 0) return null; b.write(c); m = c == "\r\n\r\n".charAt(m) ? m + 1 : c == '\r' ? 1 : 0; }
            return b.toString("ISO-8859-1");
        }
        /** The system goes on taking connections until the thread in accept() has left it. */
        @Override public void close() throws IOException {
            listener.close();
            try { accept.join(5000); } catch (InterruptedException e) { throw new IOException(e); }
        }
    }

    static String path(String head) { return head.split(" ", 3)[1]; }
    static String header(String head, String name) {
        for (String line : head.split("\r\n")) if (line.toLowerCase(Locale.ROOT).startsWith(name.toLowerCase(Locale.ROOT) + ":")) return line.substring(name.length() + 1).trim();
        return null;
    }
    static void respond(OutputStream out, String status, String headers, byte[] body) throws IOException {
        out.write(("HTTP/1.1 " + status + "\r\nContent-Length: " + body.length + "\r\n" + headers + "\r\n").getBytes(StandardCharsets.ISO_8859_1));
        out.write(body); out.flush();
    }
    static byte[] utf8(String s) { return s.getBytes(StandardCharsets.UTF_8); }
    static byte[] gzip(byte[] data) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(); try (GZIPOutputStream zip = new GZIPOutputStream(out)) { zip.write(data); } return out.toByteArray();
    }
    static String chunked(byte[] data, int size) {
        StringBuilder out = new StringBuilder();
        for (int at = 0; at < data.length; at += size) {
            int n = Math.min(size, data.length - at);
            out.append(Integer.toHexString(n)).append(";ext=1\r\n").append(new String(data, at, n, StandardCharsets.ISO_8859_1)).append("\r\n");
        }
        return out.append("0\r\nX-Trailer: 1\r\n\r\n").toString();
    }
    static String get(String url) throws IOException { return text(new LurkHttp.Request(url)); }
    static String text(LurkHttp.Request request) throws IOException {
        try (LurkHttp.Response response = LurkHttp.open(request)) {
            return response.status + " " + new String(response.body.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
    static String failure(String url, int redirects) {
        try { return "no failure: " + text(new LurkHttp.Request(url).redirects(redirects).timeouts(2000, 400)); }
        catch (IOException e) { return e.getClass().getSimpleName() + ": " + e.getMessage(); }
    }

    public static void main(String[] args) throws Exception {
        Server server = new Server();
        // Every host goes to the local server over a plain socket, so the production addresses can be used.
        List<String> dialed = Collections.synchronizedList(new ArrayList<>());
        LurkHttp.Connector local = (host, port, tls, timeout) -> { dialed.add(host + ":" + port + (tls ? " tls" : "")); return new Socket(InetAddress.getLoopbackAddress(), server.port()); };
        switch (args[0]) {
            case "cookies": {
                Recorder recorder = new Recorder();
                CookieHandler.setDefault(recorder);
                LurkHttp.connector = local;
                String cookies = "Set-Cookie: lurk_test=1; Path=/; Domain=.twitch.tv\r\nSet-Cookie2: lurk_test2=1\r\n";
                server.handler = (head, body, out, socket) -> {
                    String path = path(head);
                    String answer = path.startsWith("/v1/room/id/") ? "{\"sets\":{}}"
                        : path.startsWith("/v3/users/twitch/") ? "{\"user\":{\"style\":{\"badge_id\":\"01MINE\"}}}"
                        : path.equals("/v3/gql") ? "{\"data\":{\"cosmetics\":{\"badges\":[]}}}"
                        : path.equals("/gql") ? "{\"data\":{}}" : path.startsWith("/api/channel/hls/") ? "#EXTM3U\n" : "image";
                    respond(out, "200 OK", cookies, utf8(answer));
                };
                Class<?>[] request = {String.class, String.class, String.class, long.class, BooleanSupplier.class};
                BooleanSupplier on = () -> true;
                // Every path twice: a cookie kept from the first answer would go out with the second request.
                for (int round = 0; round < 2; round++) {
                    long deadline = System.nanoTime() / 1_000_000 + 3000;
                    check(Array.getLength(call("TwitchEmotes", "fetchFfz", new Class<?>[]{String.class}, "123")) == 0, "emote list read");
                    check(new String((byte[]) call("TwitchThirdParty", "getBytes", new Class<?>[]{String.class, int.class}, "https://cdn.7tv.app/emote/x/4x.webp", 1000)).equals("image"), "image read");
                    check("{\"data\":{}}".equals(call("TwitchRequest", "http", request, "https://gql.twitch.tv/gql", "{\"query\":\"q\"}", "client-id", deadline, on)), "Twitch query answered");
                    check("#EXTM3U\n".equals(call("TwitchRequest", "http", request, "https://usher.ttvnw.net/api/channel/hls/a.m3u8?token=t", null, "client-id", deadline, on)), "playlist read");
                    call("TwitchSevenTvBadges", "lookupSelf", new Class<?>[]{long.class}, 424242L);
                }
                check(server.heads.size() == 12, "all twelve requests reached the server: " + server.heads.size());
                check(recorder.gets.isEmpty(), "Lurk's requests asked the process's cookie jar for cookies: " + recorder.gets);
                check(recorder.puts.isEmpty(), "Lurk's requests stored cookies in the process's cookie jar: " + recorder.puts);
                for (String head : server.heads) {
                    check(!head.toLowerCase(Locale.ROOT).contains("cookie"), "a request carried a cookie header:\n" + head);
                    String host = header(head, "Host");
                    boolean twitch = host.endsWith("twitch.tv") || host.endsWith("ttvnw.net");
                    // Twitch's own hosts never learn the client is Lurk; the third parties are told, as documented.
                    check(twitch != head.contains("Lurk"), (twitch ? "Lurk named itself to " : "no Lurk user agent for ") + host + ":\n" + head);
                }
                check(server.bodies.contains("{\"query\":\"q\"}") && header(server.heads.get(2), "Client-ID").equals("client-id"), "the Twitch query's body and Client-ID");
                check(dialed.contains("gql.twitch.tv:443 tls") && dialed.contains("api.frankerfacez.com:443 tls") && dialed.contains("7tv.io:443 tls"), "production addresses: " + dialed);
                // Control: the platform's client, which Lurk's requests used before, does go through that jar.
                HttpURLConnection platform = (HttpURLConnection) new URL("http://127.0.0.1:" + server.port() + "/control").openConnection();
                check(platform.getResponseCode() == 200, "control request"); platform.getInputStream().readAllBytes(); platform.disconnect();
                check(!recorder.gets.isEmpty() && !recorder.puts.isEmpty(), "the recorder sees HttpURLConnection's cookie reads and writes");
                check("session=secret".equals(header(server.heads.get(12), "Cookie")), "and HttpURLConnection sends the jar's cookie");
                break;
            }
            case "framing": {
                LurkHttp.connector = local;
                byte[] large = new byte[70_000]; for (int i = 0; i < large.length; i++) large[i] = (byte) ('a' + i % 26);
                String words = new String(large, StandardCharsets.ISO_8859_1);
                server.handler = (head, body, out, socket) -> {
                    String path = path(head);
                    switch (path) {
                        case "/length": respond(out, "200 OK", "", utf8("plain")); break;
                        case "/chunked": out.write(("HTTP/1.1 200 OK\r\nTransfer-Encoding: chunked\r\n\r\n" + chunked(large, 4000)).getBytes(StandardCharsets.ISO_8859_1)); out.flush(); break;
                        case "/gzip": out.write("HTTP/1.1 200 OK\r\nContent-Encoding: gzip\r\nTransfer-Encoding: chunked\r\n\r\n".getBytes(StandardCharsets.ISO_8859_1));
                            out.write(chunked(gzip(large), 1000).getBytes(StandardCharsets.ISO_8859_1)); out.flush(); break;
                        case "/old": out.write("HTTP/1.0 200 OK\r\n\r\nuntil the end".getBytes(StandardCharsets.ISO_8859_1)); out.flush(); socket.close(); break;
                        case "/stale": respond(out, "200 OK", "", utf8("kept")); socket.close(); break;
                        case "/hints": out.write("HTTP/1.1 103 Early Hints\r\nLink: </x>\r\n\r\n".getBytes(StandardCharsets.ISO_8859_1)); respond(out, "200 OK", "", utf8("after hints")); break;
                        case "/empty": out.write("HTTP/1.1 204 No Content\r\n\r\n".getBytes(StandardCharsets.ISO_8859_1)); out.flush(); break;
                        case "/moved": respond(out, "302 Found", "Location: /length\r\n", utf8("moved")); break;
                        case "/loop": respond(out, "302 Found", "Location: /loop\r\n", utf8("again")); break;
                        case "/down": respond(out, "302 Found", "Location: http://plain.example/length\r\n", utf8("down")); break;
                        case "/echo": respond(out, "200 OK", "", utf8(header(head, "X-Test") + "|" + new String(body, StandardCharsets.UTF_8))); break;
                        case "/short": out.write("HTTP/1.1 200 OK\r\nContent-Length: 10\r\n\r\nabc".getBytes(StandardCharsets.ISO_8859_1)); out.flush(); socket.close(); break;
                        case "/slow": Thread.sleep(1500); respond(out, "200 OK", "", utf8("late")); break;
                        case "/headers": out.write(("HTTP/1.1 200 OK\r\nX-Long: " + "x".repeat(70_000) + "\r\n\r\n").getBytes(StandardCharsets.ISO_8859_1)); out.flush(); break;
                        default: respond(out, "404 Not Found", "", utf8("none"));
                    }
                };
                String base = "https://service.example";
                check(get(base + "/length").equals("200 plain") && get(base + "/length").equals("200 plain"), "a body with a length");
                check(server.connections.get() == 1, "the second request used the kept connection: " + server.connections.get());
                check(get(base + "/chunked").equals("200 " + words), "a chunked body with extensions and a trailer");
                check(get(base + "/gzip").equals("200 " + words), "a gzip body is unpacked");
                check(header(server.heads.get(3), "Accept-Encoding").equals("gzip"), "and was asked for");
                check(get(base + "/hints").equals("200 after hints"), "an interim answer is skipped");
                check(get(base + "/empty").equals("204 "), "an answer without a body");
                check(get(base + "/missing").equals("404 none"), "an error status is the caller's to judge");
                check(server.connections.get() == 1, "all of them over one connection: " + server.connections.get());
                check(get(base + "/old").equals("200 until the end"), "a body that ends with the connection");
                check(get(base + "/length").equals("200 plain") && server.connections.get() == 2, "which is not reused: " + server.connections.get());
                // The server drops a connection Lurk kept: the next request notices and goes out again, once.
                check(get(base + "/stale").equals("200 kept"), "answer before the drop");
                Thread.sleep(100);
                check(get(base + "/length").equals("200 plain") && server.connections.get() == 3, "a dropped kept connection is replaced: " + server.connections.get());
                check(text(new LurkHttp.Request(base + "/echo").header("X-Test", "yes").header("Cookie", "a=b").post("application/json", utf8("{\"a\":1}"))).equals("200 yes|{\"a\":1}"), "a POST's headers and body");
                String posted = server.heads.get(server.heads.size() - 1);
                check(posted.startsWith("POST /echo HTTP/1.1\r\nHost: service.example\r\n") && header(posted, "Content-Type").equals("application/json")
                    && header(posted, "Content-Length").equals("7") && header(posted, "Cookie") == null && header(posted, "User-Agent") == null,
                    "only what the caller gave is sent, and never a cookie:\n" + posted);
                check(text(new LurkHttp.Request(base + "/moved").redirects(5)).equals("200 plain"), "a redirect is followed when asked");
                check(get(base + "/moved").equals("302 moved"), "and not otherwise");
                check(text(new LurkHttp.Request(base + "/loop").redirects(5)).equals("302 again"), "a redirect loop ends");
                check(failure(base + "/down", 5).contains("https to http"), "no redirect from https to http: " + failure(base + "/down", 5));
                check(failure(base + "/short", 0).startsWith("EOFException"), "a body cut short is an error: " + failure(base + "/short", 0));
                check(failure(base + "/headers", 0).contains("too long"), "endless headers are refused: " + failure(base + "/headers", 0));
                long start = System.nanoTime();
                check(failure(base + "/slow", 0).startsWith("SocketTimeoutException"), "a slow answer times out: " + failure(base + "/slow", 0));
                check(System.nanoTime() - start < 1_400_000_000L, "within the read timeout, each time");
                try { new LurkHttp.Request(base).header("X-Test", "a\r\nCookie: b=c"); throw new AssertionError("a header with a line break was accepted"); }
                catch (IllegalArgumentException expected) { }
                for (String bad : new String[]{"ftp://service.example/x", "https://user:pass@service.example/x", "https:///x", "not a url"})
                    check(!failure(bad, 0).startsWith("no failure"), "refused address " + bad);
                // Plain HTTP only where the app's own rule allows cleartext.
                int before = server.connections.get();
                android.security.NetworkSecurityPolicy.cleartext = false;
                check(failure("http://service.example/length", 0).contains("cleartext"), "cleartext refused: " + failure("http://service.example/length", 0));
                check(server.connections.get() == before, "without connecting");
                android.security.NetworkSecurityPolicy.cleartext = true;
                check(get("http://service.example/length").equals("200 plain"), "and allowed where the app allows it");
                break;
            }
            case "proxy": {
                // The system's HTTP proxy: a tunnel is asked for, then the request goes through it.
                AtomicBoolean refuse = new AtomicBoolean();
                server.handler = (head, body, out, socket) -> {
                    if (head.startsWith("CONNECT ")) {
                        out.write((refuse.get() ? "HTTP/1.1 403 Forbidden\r\n\r\n" : "HTTP/1.1 200 Connection established\r\n\r\n").getBytes(StandardCharsets.ISO_8859_1)); out.flush();
                    } else respond(out, "200 OK", "", utf8("through the proxy"));
                };
                ProxySelector.setDefault(new ProxySelector() {
                    @Override public List<Proxy> select(URI uri) {
                        return "proxied.example".equals(uri.getHost())
                            ? List.of(new Proxy(Proxy.Type.HTTP, new InetSocketAddress(InetAddress.getLoopbackAddress(), server.port()))) : List.of(Proxy.NO_PROXY);
                    }
                    @Override public void connectFailed(URI uri, SocketAddress address, IOException failure) { }
                });
                check(get("http://proxied.example:8080/thing").equals("200 through the proxy"), "request through the proxy");
                check(server.heads.get(0).startsWith("CONNECT proxied.example:8080 HTTP/1.1\r\nHost: proxied.example:8080\r\n") && server.heads.get(1).startsWith("GET /thing HTTP/1.1\r\nHost: proxied.example:8080\r\n"),
                    "a tunnel, then the request: " + server.heads);
                refuse.set(true);
                check(failure("http://proxied.example:8081/thing", 0).contains("refused a tunnel"), "a proxy that refuses: " + failure("http://proxied.example:8081/thing", 0));
                server.close();
                check(failure("http://proxied.example:8082/thing", 0).contains("no connection to the proxy: ConnectException"), "a proxy that isn't there: " + failure("http://proxied.example:8082/thing", 0));
                break;
            }
            default: throw new AssertionError(args[0]);
        }
        server.close();
        System.out.println("PASS http " + args[0]);
    }
}
