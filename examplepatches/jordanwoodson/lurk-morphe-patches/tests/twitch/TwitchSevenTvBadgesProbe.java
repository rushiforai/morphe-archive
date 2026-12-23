import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.lang.reflect.*;
import io.github.jordanwoodson.extension.shared.settings.Settings;
import io.github.jordanwoodson.extension.shared.twitch.*;

/** 7TV badges: event parsing, the badge pipeline, and the WebSocket client against a local server. */
public class TwitchSevenTvBadgesProbe {
    static final String ROOT = "io.github.jordanwoodson.extension.shared.twitch.";
    static void check(boolean ok, String why) { if (!ok) throw new AssertionError(why); }

    static Class<?> cls() throws Exception { return Class.forName(ROOT + "TwitchSevenTvBadges"); }
    static Object call(String name, Class<?>[] types, Object... args) throws Exception {
        Method m = cls().getDeclaredMethod(name, types); m.setAccessible(true);
        try { return m.invoke(null, args); } catch (InvocationTargetException e) { throw (Exception) e.getCause(); }
    }
    static List<?> rn(String userId) throws Exception {
        Method m = TwitchBadges.class.getDeclaredMethod("cachedRn", String.class); m.setAccessible(true); return (List<?>) m.invoke(null, userId);
    }
    static String[] describeBadge(String url) throws Exception {
        Method m = TwitchBadges.class.getDeclaredMethod("describe", String.class); m.setAccessible(true); return (String[]) m.invoke(null, url);
    }
    static boolean handle(String json) throws Exception { return (Boolean) call("handle", new Class[]{String.class}, json); }
    static Map<?,?> map(String field) throws Exception { Field f = cls().getDeclaredField(field); f.setAccessible(true); return (Map<?,?>) f.get(null); }
    static void set(String field, Object value) throws Exception { Field f = cls().getDeclaredField(field); f.setAccessible(true); f.set(null, value); }
    interface Opener { Socket open(String host) throws IOException; }
    /** The package-private Transport interface, implemented through a proxy. */
    static void transport(Opener opener) throws Exception {
        Class<?> type = Class.forName(ROOT + "TwitchSevenTvBadges$Transport");
        set("transport", java.lang.reflect.Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
            (proxy, method, a) -> method.getName().equals("open") ? opener.open((String) a[0]) : null));
    }

    static String cosmetic(String type, String id, String tooltip, String files) {
        return "{\"op\":0,\"d\":{\"type\":\"" + type + "\",\"body\":{\"id\":\"" + id + "\",\"kind\":10,\"object\":{\"id\":\"" + id
            + "\",\"kind\":\"BADGE\",\"data\":{\"id\":\"" + id + "\",\"name\":\"n\",\"tooltip\":\"" + tooltip
            + "\",\"host\":{\"url\":\"//cdn.7tv.app/badge/" + id + "\",\"files\":[" + files + "]}}}}}}";
    }
    static String file(String name, int width, int frames) {
        return "{\"name\":\"" + name + "\",\"static_name\":\"" + name.replace(".webp", "_static.webp") + "\",\"width\":" + width
            + ",\"height\":" + width + ",\"frame_count\":" + frames + ",\"format\":\"WEBP\"}";
    }
    static String entitlement(String type, String badge, String twitchId) {
        return "{\"op\":0,\"d\":{\"type\":\"" + type + "\",\"body\":{\"id\":\"0\",\"kind\":10,\"object\":{\"id\":\"0\",\"kind\":\"BADGE\",\"ref_id\":\""
            + badge + "\",\"user\":{\"id\":\"u\",\"username\":\"x\",\"connections\":[{\"id\":\"7426574\",\"platform\":\"KICK\"},{\"id\":\""
            + twitchId + "\",\"platform\":\"TWITCH\",\"username\":\"x\"}]}}}}}";
    }

    /** The native badge path for a sender with {@code id}, through TwitchSevenTvBadges.add. */
    static List badgesFor(long id) throws Exception {
        Method m = cls().getDeclaredMethod("add", List.class, List.class, long.class, Class.class); m.setAccessible(true);
        List out = (List) m.invoke(null, null, new ArrayList(List.of("stock")), id, Model.class);
        return out == null ? List.of("stock") : out;
    }

    /** A badge model double: Twitch's (name, url) constructor. */
    public static final class Model { public final String name, url; Model(String n, String u) { name = n; url = u; } }

    public static void main(String[] args) throws Exception {
        switch (args[0]) {
            case "events": {
                Settings.values.put("badges_7tv", "true");
                String files = file("1x.webp", 18, 1) + "," + file("2x.webp", 36, 1) + "," + file("3x.webp", 54, 4) + "," + file("4x.webp", 72, 1);
                check(handle(cosmetic("cosmetic.create", "01BADGE", "Sub tier 3", files)), "cosmetic handled");
                check(handle("not json") && handle("{\"op\":2}") && handle("{\"op\":1,\"d\":{}}"), "noise ignored");
                check(!handle("{\"op\":4}") && !handle("{\"op\":7}"), "reconnect requests end the session");
                check(handle(entitlement("entitlement.create", "01BADGE", "123456789")), "entitlement handled");
                check(handle(entitlement("entitlement.create", "01UNKNOWN", "555")), "unknown badge kept until its cosmetic arrives");
                // Non-badge cosmetics and entitlements (paints, emote sets) and odd shapes are ignored.
                check(handle("{\"op\":0,\"d\":{\"type\":\"entitlement.create\",\"body\":{\"object\":{\"kind\":\"EMOTE_SET\",\"ref_id\":\"x\",\"user\":{\"connections\":[{\"id\":\"9\",\"platform\":\"TWITCH\"}]}}}}}"), "emote set ignored");
                check(handle("{\"op\":0,\"d\":{\"type\":\"cosmetic.create\",\"body\":{\"object\":{\"kind\":\"PAINT\",\"data\":{\"id\":\"p\"}}}}}"), "paint ignored");
                check(handle(cosmetic("cosmetic.create", "01EVIL", "evil", "{\"name\":\"../x.webp\",\"width\":18}")) &&
                    handle("{\"op\":0,\"d\":{\"type\":\"cosmetic.create\",\"body\":{\"object\":{\"kind\":\"BADGE\",\"data\":{\"id\":\"01OFF\",\"host\":{\"url\":\"//evil.example/b\",\"files\":[" + file("1x.webp", 18, 1) + "]}}}}}}"),
                    "bad hosts and names handled");
                check(!map("BADGES").containsKey("01EVIL") && !map("BADGES").containsKey("01OFF"), "only cdn.7tv.app files with plain names are kept");
                check(map("USERS").get(9L) == null, "emote set entitlement adds no badge");
                List<?> badges = rn("123456789");
                check(badges != null && badges.size() == 1, "RN snapshot has the 7TV badge: " + badges);
                String[] rn = (String[]) badges.get(0);
                check(rn[0].equals("Sub tier 3") && rn[1].equals("https://cdn.7tv.app/badge/01BADGE/3x_static.webp"), "largest file up to 3x, its still copy when animated: " + rn[1]);
                check(rn("555").isEmpty(), "no badge without its cosmetic");
                String[] described = describeBadge(rn[1]);
                check(described != null && described[0].equals("7TV badge") && described[1].equals("Sub tier 3"), "describe: " + Arrays.toString(described));
                // Native chat line: appended after Twitch's own badges, through the model constructor.
                List stock = new ArrayList(List.of("twitch-badge"));
                List out = (List) call("add", new Class[]{List.class, List.class, long.class, Class.class}, null, stock, 123456789L, Model.class);
                check(out != null && out.size() == 2 && ((Model) out.get(1)).url.equals(rn[1]) && ((Model) out.get(1)).name.equals("7tv-01badge"), "native badge model");
                check(call("add", new Class[]{List.class, List.class, long.class, Class.class}, null, stock, 42L, Model.class) == null, "no badge, list untouched");
                // A changed badge replaces; delete removes; the switch off hides everything without clearing.
                check(handle(entitlement("entitlement.create", "01OTHER", "123456789")) && handle(cosmetic("cosmetic.create", "01OTHER", "Other", file("2x.webp", 36, 1))), "replace");
                check(((String[]) rn("123456789").get(0))[0].equals("Other"), "replaced badge");
                check(handle(entitlement("entitlement.delete", "01OTHER", "123456789")), "delete handled");
                check(rn("123456789").isEmpty(), "deleted");
                check(handle(entitlement("entitlement.create", "01BADGE", "123456789")), "re-add");
                Settings.values.put("badges_7tv", "false");
                check(rn("123456789").isEmpty(), "off: nothing shown");
                check(!map("USERS").isEmpty(), "off: nothing forgotten");
                // Bounded: the oldest holders go first.
                Settings.values.put("badges_7tv", "true");
                for (int i = 0; i < 20_010; i++) handle(entitlement("entitlement.create", "01BADGE", String.valueOf(1_000_000 + i)));
                check(map("USERS").size() == 20_000, "bounded holders: " + map("USERS").size());
                check(map("USERS").get(1_000_000L) == null && map("USERS").get(1_020_009L) != null, "oldest dropped");
                break;
            }
            case "socket": {
                // A tiny RFC 6455 server on localhost: handshake, three message sizes, a ping, a fragmented
                // message, then the client's subscriptions are checked and the socket is closed by the server.
                ServerSocket server = new ServerSocket(0, 1, InetAddress.getLoopbackAddress());
                BlockingQueue<String> received = new LinkedBlockingQueue<>();
                CountDownLatch closedByClient = new CountDownLatch(1);
                AtomicReference<Throwable> serverFailure = new AtomicReference<>();
                Thread serverThread = new Thread(() -> {
                    try (Socket s = server.accept()) {
                        InputStream in = new BufferedInputStream(s.getInputStream()); OutputStream out = s.getOutputStream();
                        String headers = readHeaders(in);
                        check(headers.startsWith("GET /v3 HTTP/1.1") && headers.contains("User-Agent: Lurk (") && !headers.toLowerCase().contains("cookie"), "client handshake: " + headers);
                        String key = headers.replaceAll("(?s).*Sec-WebSocket-Key: ([^\\r]+).*", "$1");
                        String accept = Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-1").digest((key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").getBytes(StandardCharsets.US_ASCII)));
                        out.write(("HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Accept: " + accept + "\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
                        out.flush();
                        // The client subscribes twice before reading.
                        received.add(readMasked(in)); received.add(readMasked(in));
                        sendText(out, "{\"op\":1,\"d\":{\"heartbeat_interval\":30000}}", 0x81);
                        sendText(out, cosmetic("cosmetic.create", "01SOCK", "Socket badge", file("2x.webp", 36, 1)), 0x81);
                        String big = entitlement("entitlement.create", "01SOCK", "777").replace("\"username\":\"x\"", "\"username\":\"" + "y".repeat(70_000) + "\"");
                        sendText(out, big, 0x81);
                        // Ping: the client must answer with a pong carrying the payload.
                        out.write(new byte[]{(byte) 0x89, 3, 'h', 'i', '!'}); out.flush();
                        byte[] pong = readFrame(in);
                        check(pong[0] == (byte) 0x8a && new String(pong, 2 + 4, 3, StandardCharsets.US_ASCII).equals("hi!") || unmask(pong).equals("hi!"), "pong echoes the ping payload");
                        // Fragmented text: two frames.
                        String frag = entitlement("entitlement.create", "01SOCK", "778");
                        sendText(out, frag.substring(0, 20), 0x01); sendText(out, frag.substring(20), 0x80);
                        // A reconnect to another channel: expect two unsubscribes and two subscribes.
                        received.add("MARK");
                        for (int i = 0; i < 4; i++) received.add(readMasked(in));
                        // Server close.
                        out.write(new byte[]{(byte) 0x88, 0}); out.flush();
                        byte[] close = readFrame(in);
                        check((close[0] & 0x0f) == 8, "client answers close");
                        closedByClient.countDown();
                    } catch (Throwable t) { serverFailure.set(t); closedByClient.countDown(); }
                }, "fake-7tv");
                serverThread.setDaemon(true); serverThread.start();
                int port = server.getLocalPort();
                transport(host -> { check(host.equals("events.7tv.io"), "host"); return new Socket(InetAddress.getLoopbackAddress(), port); });
                Settings.values.put("badges_7tv", "true");
                call("onChannel", new Class[]{String.class}, "71092938");
                call("ensure", new Class[]{});
                String sub1 = received.poll(5, TimeUnit.SECONDS), sub2 = received.poll(5, TimeUnit.SECONDS);
                check(sub1 != null && sub1.contains("\"op\":35") && sub1.contains("\"type\":\"entitlement.*\"") && sub1.contains("\"id\":\"71092938\"") && sub1.contains("\"ctx\":\"channel\"") && sub1.contains("\"platform\":\"TWITCH\""), "entitlement subscription: " + sub1);
                check(sub2 != null && sub2.contains("\"type\":\"cosmetic.*\""), "cosmetic subscription: " + sub2);
                long t0 = System.nanoTime();
                while (map("USERS").get(778L) == null && System.nanoTime() - t0 < 5_000_000_000L) Thread.sleep(20);
                check("01SOCK".equals(map("USERS").get(777L)), "large frame (70 KB, 8-byte length) parsed");
                check("01SOCK".equals(map("USERS").get(778L)), "fragmented message parsed");
                check(map("BADGES").containsKey("01SOCK"), "medium frame (2-byte length) parsed");
                call("onChannel", new Class[]{String.class}, "12345");
                String mark = received.poll(5, TimeUnit.SECONDS); check("MARK".equals(mark), "mark: " + mark);
                List<String> resub = new ArrayList<>(); for (int i = 0; i < 4; i++) resub.add(received.poll(5, TimeUnit.SECONDS));
                check(resub.stream().filter(m -> m != null && m.contains("\"op\":36") && m.contains("71092938")).count() == 2, "two unsubscribes: " + resub);
                check(resub.stream().filter(m -> m != null && m.contains("\"op\":35") && m.contains("12345")).count() == 2, "two subscribes: " + resub);
                check(closedByClient.await(5, TimeUnit.SECONDS), "server saw the close");
                if (serverFailure.get() != null) throw new AssertionError("server side", serverFailure.get());
                Thread.sleep(100);
                Field cur = cls().getDeclaredField("current"); cur.setAccessible(true);
                Object connection = cur.get(null);
                Method alive = connection == null ? null : connection.getClass().getDeclaredMethod("alive");
                if (alive != null) alive.setAccessible(true);
                check(alive == null || !(Boolean) alive.invoke(connection), "connection ended");
                server.close();
                break;
            }
            case "self": {
                // My 7TV badge (issue 60): one lookup of the signed-in account's own badge, by its Twitch user ID.
                Settings.values.put("badges_7tv", "true");
                transport(host -> { throw new IOException("no event service in this scenario"); });
                java.util.List<String> asked = java.util.Collections.synchronizedList(new ArrayList<>());
                String profile = "{\"id\":\"424242\",\"user\":{\"id\":\"01USER\",\"style\":{\"color\":1,\"badge_id\":\"01MINE\"}}}";
                String gql = "{\"data\":{\"cosmetics\":{\"badges\":[{\"id\":\"01MINE\",\"name\":\"Event Winner\",\"tooltip\":\"Event Winner\","
                    + "\"host\":{\"url\":\"//cdn.7tv.app/badge/01MINE\",\"files\":[" + file("1x.webp", 18, 100) + "," + file("2x.webp", 36, 100) + "]}}]}}}";
                Class<?> fetchType = Class.forName(ROOT + "TwitchSevenTvBadges$Fetch");
                set("fetch", java.lang.reflect.Proxy.newProxyInstance(fetchType.getClassLoader(), new Class<?>[]{fetchType}, (proxy, method, a) -> {
                    if (!method.getName().equals("get")) return null;
                    asked.add(a[0] + (a[1] == null ? "" : " POST"));
                    return ((String) a[0]).endsWith("/gql") ? gql : profile;
                }));
                set("signedInUser", (java.util.function.LongSupplier) () -> 424242L);
                // Off (unregistered or false): no lookup.
                call("ensureSelf", new Class[]{});
                Settings.values.put("badges_7tv_self", "false");
                call("ensureSelf", new Class[]{});
                Thread.sleep(200);
                check(asked.isEmpty(), "no lookup while My 7TV badge is off: " + asked);
                Settings.values.put("badges_7tv_self", "true");
                call("ensureSelf", new Class[]{});
                for (int i = 0; i < 50 && rn("424242").isEmpty(); i++) Thread.sleep(20);
                check(asked.equals(List.of("https://7tv.io/v3/users/twitch/424242", "https://7tv.io/v3/gql POST")),
                    "one profile and one badge request: " + asked);
                List<?> mine = rn("424242");
                check(mine.size() == 1 && ((String[]) mine.get(0))[0].equals("Event Winner")
                    && ((String[]) mine.get(0))[1].equals("https://cdn.7tv.app/badge/01MINE/2x_static.webp"), "own badge, still image");
                check(rn("555").isEmpty(), "nobody else gets it");
                List out = TwitchSevenTvBadgesProbe.badgesFor(424242L);
                check(out.size() == 2, "native line gets it too: " + out.size());
                call("ensureSelf", new Class[]{});
                Thread.sleep(100);
                check(asked.size() == 2, "looked up once per account");
                // Turned off while 7TV badges stays on: the badge goes at once, and comes back without a new lookup.
                Settings.values.put("badges_7tv_self", "false");
                check(rn("424242").isEmpty() && badgesFor(424242L).size() == 1, "My 7TV badge off: the badge goes without a restart");
                Settings.values.put("badges_7tv_self", "true");
                check(rn("424242").size() == 1 && asked.size() == 2, "on again: the badge found before");
                // No badge chosen: nothing, and no definition request.
                set("selfUser", 0L); set("selfBadge", null); asked.clear();
                String none = "{\"id\":\"424242\",\"user\":{\"id\":\"01USER\",\"style\":{\"color\":1}}}";
                set("fetch", java.lang.reflect.Proxy.newProxyInstance(fetchType.getClassLoader(), new Class<?>[]{fetchType},
                    (proxy, method, a) -> { asked.add((String) a[0]); return none; }));
                map("BADGES").clear();
                call("ensureSelf", new Class[]{});
                Thread.sleep(200);
                check(asked.size() == 1 && rn("424242").isEmpty(), "no badge chosen: one request, no badge");
                // Signed out: nothing.
                set("selfUser", 0L); asked.clear();
                set("signedInUser", (java.util.function.LongSupplier) () -> 0L);
                call("ensureSelf", new Class[]{});
                Thread.sleep(100);
                check(asked.isEmpty(), "signed out: no lookup");
                break;
            }
            case "off": {
                AtomicInteger attempts = new AtomicInteger();
                transport(host -> { attempts.incrementAndGet(); throw new IOException("no"); });
                Settings.values.put("badges_7tv", "false");
                call("onChannel", new Class[]{String.class}, "1");
                call("ensure", new Class[]{});
                call("requestRn", new Class[]{String.class, java.util.function.BooleanSupplier.class}, "1", (java.util.function.BooleanSupplier) () -> true);
                Settings.values.remove("badges_7tv");
                List out = TwitchBadges.badges(new ArrayList(List.of("x")), new Object(), Model.class);
                Thread.sleep(200);
                check(attempts.get() == 0, "no connection while off or unregistered");
                check(out.size() == 1, "stock badges untouched");
                // Registered and on, but no channel yet: still nothing to connect to.
                Settings.values.put("badges_7tv", "true");
                set("channel", null);
                call("ensure", new Class[]{});
                Thread.sleep(200);
                check(attempts.get() == 0, "no channel, no connection");
                // With a channel, a failing transport is retried only after the retry delay.
                call("onChannel", new Class[]{String.class}, "1");
                call("ensure", new Class[]{});
                Thread.sleep(300);
                call("ensure", new Class[]{});
                Thread.sleep(300);
                check(attempts.get() == 1, "one attempt, then a retry delay: " + attempts.get());
                break;
            }
            case "ui-thread": {
                // Chat reports a channel change on the UI thread, where Android refuses network I/O with a
                // RuntimeException. The socket here refuses writes from this thread the same way.
                Thread ui = Thread.currentThread();
                BlockingQueue<String> received = new LinkedBlockingQueue<>();
                ServerSocket server = serve(received, (in, out) -> { while (true) received.add(readMasked(in)); });
                CountDownLatch opening = new CountDownLatch(1), open = new CountDownLatch(1);
                transport(host -> {
                    opening.countDown();
                    try { open.await(); } catch (InterruptedException e) { throw new IOException(e); }
                    return new GuardedSocket(new Socket(InetAddress.getLoopbackAddress(), server.getLocalPort()), ui);
                });
                Settings.values.put("badges_7tv", "true");
                call("onChannel", new Class[]{String.class}, "111");
                call("ensure", new Class[]{});
                // A channel change while the connection is still opening: it subscribes to the new channel.
                check(opening.await(2, TimeUnit.SECONDS), "connection opening");
                call("onChannel", new Class[]{String.class}, "222");
                open.countDown();
                for (int i = 0; i < 2; i++) {
                    String first = received.poll(3, TimeUnit.SECONDS);
                    check(first != null && first.contains("\"op\":35") && first.contains("\"id\":\"222\""), "subscribed to the channel wanted when it opened: " + first);
                }
                // A change on an open connection, from the "UI thread": nothing is written on this thread, the
                // call returns, and the service still hears of it.
                call("onChannel", new Class[]{String.class}, "333");
                List<String> moved = new ArrayList<>();
                for (int i = 0; i < 4; i++) moved.add(received.poll(3, TimeUnit.SECONDS));
                check(moved.stream().filter(m -> m != null && m.contains("\"op\":36") && m.contains("\"id\":\"222\"")).count() == 2
                    && moved.stream().filter(m -> m != null && m.contains("\"op\":35") && m.contains("\"id\":\"333\"")).count() == 2,
                    "the subscription moved, written off the UI thread: " + moved);
                check(alive(), "the connection stays");
                check(received.poll(200, TimeUnit.MILLISECONDS) == null, "nothing more was sent");
                // A resubscription that fails closes the connection, so the next chat line opens one for the
                // channel that is wanted instead of staying on the previous channel for good.
                GuardedSocket.failWrites = true;
                call("onChannel", new Class[]{String.class}, "444");
                long end = System.nanoTime() + 3_000_000_000L;
                while (alive() && System.nanoTime() < end) Thread.sleep(20);
                check(!alive(), "a failed resubscription ends the connection");
                GuardedSocket.failWrites = false;
                call("ensure", new Class[]{});
                String again = received.poll(3, TimeUnit.SECONDS);
                check(again != null && again.contains("\"op\":35") && again.contains("\"id\":\"444\""), "and the next one subscribes to the new channel: " + again);
                server.close();
                break;
            }
            case "dead": {
                // A connection nothing closes but nothing arrives on any more (a network change): after two
                // missed heartbeats it is given up and opened again.
                set("pollMs", 100);
                AtomicInteger connections = new AtomicInteger();
                BlockingQueue<String> received = new LinkedBlockingQueue<>();
                ServerSocket server = serve(received, (in, out) -> {
                    connections.incrementAndGet();
                    received.add(readMasked(in)); received.add(readMasked(in));
                    sendText(out, "{\"op\":1,\"d\":{\"heartbeat_interval\":1000}}", 0x81);
                    // Heartbeats for longer than two intervals, then silence with the socket left open.
                    for (int i = 0; i < 14; i++) { Thread.sleep(250); sendText(out, "{\"op\":2,\"d\":{\"count\":" + i + "}}", 0x81); }
                    received.add("QUIET");
                    Thread.sleep(60_000);
                });
                transport(host -> new Socket(InetAddress.getLoopbackAddress(), server.getLocalPort()));
                Settings.values.put("badges_7tv", "true");
                call("onChannel", new Class[]{String.class}, "111");
                call("ensure", new Class[]{});
                String quiet; do { quiet = received.poll(6, TimeUnit.SECONDS); check(quiet != null, "heartbeats sent"); } while (!quiet.equals("QUIET"));
                check(alive() && connections.get() == 1, "alive while heartbeats arrive, past two intervals");
                long start = System.nanoTime();
                while (alive() && System.nanoTime() - start < 6_000_000_000L) Thread.sleep(20);
                long took = (System.nanoTime() - start) / 1_000_000;
                check(!alive(), "a silent connection is given up");
                check(took >= 1500 && took < 4500, "after two missed heartbeats, not at once and not much later: " + took + " ms");
                // The next chat line opens a new one (after the short delay of a dropped connection).
                Thread.sleep(1100);
                call("ensure", new Class[]{});
                String sub = received.poll(3, TimeUnit.SECONDS);
                check(sub != null && sub.contains("\"op\":35") && connections.get() == 2, "connected again: " + sub);
                server.close();
                break;
            }
            case "refused": {
                // A service that answers and then ends every session: each wait is twice the last, up to a minute.
                AtomicInteger sessions = new AtomicInteger();
                BlockingQueue<String> received = new LinkedBlockingQueue<>();
                ServerSocket server = serve(received, (in, out) -> {
                    received.add(readMasked(in)); received.add(readMasked(in));
                    if (sessions.incrementAndGet() == 10) Thread.sleep(400);
                    sendText(out, "{\"op\":7,\"d\":{\"code\":4000}}", 0x81);
                    readFrame(in);
                });
                transport(host -> new Socket(InetAddress.getLoopbackAddress(), server.getLocalPort()));
                Settings.values.put("badges_7tv", "true");
                call("onChannel", new Class[]{String.class}, "111");
                List<Long> waits = new ArrayList<>();
                Field retryAt = cls().getDeclaredField("retryAt"); retryAt.setAccessible(true);
                for (int i = 1; i <= 11; i++) {
                    if (i == 10) set("shortSessionMs", 300L); // The tenth lasts longer than that, the eleventh doesn't.
                    set("retryAt", 0L);
                    call("ensure", new Class[]{});
                    long end = System.nanoTime() + 3_000_000_000L;
                    while (alive() && System.nanoTime() < end) Thread.sleep(5);
                    check(!alive() && sessions.get() == i, "session " + i + " ended by the service");
                    waits.add(Math.round((retryAt.getLong(null) - android.os.SystemClock.elapsedRealtime()) / 1000.0));
                    call("ensure", new Class[]{});
                    Thread.sleep(20);
                    check(sessions.get() == i, "a chat line during the wait opens nothing");
                }
                check(waits.equals(List.of(1L, 2L, 4L, 8L, 16L, 32L, 60L, 60L, 60L, 1L, 1L)), "waits in seconds: " + waits);
                server.close();
                break;
            }
            case "stalls": {
                set("pollMs", 150); set("handshakeTimeoutMs", 300);
                // A server that accepts the connection and never answers the handshake.
                ServerSocket silent = new ServerSocket(0, 5, InetAddress.getLoopbackAddress());
                transport(host -> new Socket(InetAddress.getLoopbackAddress(), silent.getLocalPort()));
                Settings.values.put("badges_7tv", "true");
                call("onChannel", new Class[]{String.class}, "111");
                call("ensure", new Class[]{});
                Socket held = silent.accept();
                long end = System.nanoTime() + 2_000_000_000L;
                while (alive() && System.nanoTime() < end) Thread.sleep(20);
                check(!alive(), "a handshake that never answers is given up");
                check(closedByPeer(held), "and its socket is closed");
                silent.close();
                // A frame that stops halfway: the connection ends rather than reading the rest as a new frame.
                set("retryAt", 0L);
                BlockingQueue<String> received = new LinkedBlockingQueue<>();
                ServerSocket server = serve(received, (in, out) -> {
                    received.add(readMasked(in)); received.add(readMasked(in));
                    out.write(new byte[]{(byte) 0x81, 40, '{', '"', 'o'}); out.flush();
                    Thread.sleep(60_000);
                });
                transport(host -> new Socket(InetAddress.getLoopbackAddress(), server.getLocalPort()));
                call("ensure", new Class[]{});
                check(received.poll(3, TimeUnit.SECONDS) != null && received.poll(3, TimeUnit.SECONDS) != null, "subscribed");
                check(alive(), "connected");
                end = System.nanoTime() + 2_000_000_000L;
                while (alive() && System.nanoTime() < end) Thread.sleep(20);
                check(!alive(), "a frame cut off ends the connection");
                server.close();
                break;
            }
            case "idle": {
                // Ten minutes without a chat line close the connection, even though heartbeats keep arriving.
                set("pollMs", 150);
                BlockingQueue<String> received = new LinkedBlockingQueue<>();
                ServerSocket server = serve(received, (in, out) -> {
                    received.add(readMasked(in)); received.add(readMasked(in));
                    while (true) { Thread.sleep(50); sendText(out, "{\"op\":2,\"d\":{}}", 0x81); }
                });
                transport(host -> new Socket(InetAddress.getLoopbackAddress(), server.getLocalPort()));
                Settings.values.put("badges_7tv", "true");
                call("onChannel", new Class[]{String.class}, "111");
                call("ensure", new Class[]{});
                check(received.poll(3, TimeUnit.SECONDS) != null && received.poll(3, TimeUnit.SECONDS) != null, "subscribed");
                Thread.sleep(400);
                check(alive(), "kept while chat lines are recent");
                set("lastUse", android.os.SystemClock.elapsedRealtime() - 11 * 60_000L);
                long end = System.nanoTime() + 2_000_000_000L;
                while (alive() && System.nanoTime() < end) Thread.sleep(20);
                check(!alive(), "closed after ten minutes without a chat line");
                server.close();
                break;
            }
            default: throw new AssertionError(args[0]);
        }
        System.out.println("PASS " + args[0]);
    }

    interface Session { void run(InputStream in, OutputStream out) throws Exception; }
    /** A local event server: answers the WebSocket handshake of each connection, then runs {@code session}. */
    static ServerSocket serve(BlockingQueue<String> received, Session session) throws IOException {
        ServerSocket server = new ServerSocket(0, 5, InetAddress.getLoopbackAddress());
        Thread accept = new Thread(() -> {
            while (!server.isClosed()) {
                Socket socket; try { socket = server.accept(); } catch (IOException e) { return; }
                Thread one = new Thread(() -> {
                    try (Socket s = socket) {
                        InputStream in = new BufferedInputStream(s.getInputStream()); OutputStream out = s.getOutputStream();
                        String key = readHeaders(in).replaceAll("(?s).*Sec-WebSocket-Key: ([^\\r]+).*", "$1");
                        String accepted = Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-1").digest((key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").getBytes(StandardCharsets.US_ASCII)));
                        out.write(("HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Accept: " + accepted + "\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
                        out.flush();
                        session.run(in, out);
                    } catch (Throwable ended) { /* The client went away. */ }
                }, "fake-7tv"); one.setDaemon(true); one.start();
            }
        }, "fake-7tv-accept"); accept.setDaemon(true); accept.start();
        return server;
    }
    static boolean alive() throws Exception {
        Field cur = cls().getDeclaredField("current"); cur.setAccessible(true);
        Object connection = cur.get(null);
        if (connection == null) return false;
        Method alive = connection.getClass().getDeclaredMethod("alive"); alive.setAccessible(true);
        return (Boolean) alive.invoke(connection);
    }
    static boolean closedByPeer(Socket socket) {
        try { socket.setSoTimeout(1000); InputStream in = socket.getInputStream(); while (in.read() >= 0) { } return true; }
        catch (SocketTimeoutException open) { return false; } catch (IOException e) { return true; }
    }
    /** A socket whose writes fail on {@code ui} the way Android fails network I/O on the main thread. */
    static final class GuardedSocket extends Socket {
        static volatile boolean failWrites;
        final Socket real; final Thread ui;
        GuardedSocket(Socket real, Thread ui) { this.real = real; this.ui = ui; }
        @Override public InputStream getInputStream() throws IOException { return real.getInputStream(); }
        @Override public OutputStream getOutputStream() throws IOException {
            OutputStream out = real.getOutputStream();
            return new OutputStream() {
                void guard() throws IOException {
                    if (Thread.currentThread() == ui) throw new IllegalStateException("NetworkOnMainThreadException");
                    if (failWrites) throw new IllegalStateException("write failed");
                }
                @Override public void write(int b) throws IOException { guard(); out.write(b); }
                @Override public void write(byte[] b, int off, int len) throws IOException { guard(); out.write(b, off, len); }
                @Override public void flush() throws IOException { out.flush(); }
            };
        }
        @Override public void setSoTimeout(int timeout) throws SocketException { real.setSoTimeout(timeout); }
        @Override public synchronized void close() throws IOException { real.close(); }
        @Override public boolean isClosed() { return real.isClosed(); }
    }

    static String readHeaders(InputStream in) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream(); int m = 0;
        while (m < 4) { int c = in.read(); if (c < 0) throw new EOFException(); b.write(c); m = c == "\r\n\r\n".charAt(m) ? m + 1 : c == '\r' ? 1 : 0; }
        return b.toString("ISO-8859-1");
    }
    static byte[] readFrame(InputStream in) throws IOException {
        int first = in.read(), second = in.read(); long len = second & 0x7f; int extra = len == 126 ? 2 : len == 127 ? 8 : 0;
        byte[] ext = in.readNBytes(extra);
        if (extra == 2) len = ((ext[0] & 0xff) << 8) | (ext[1] & 0xff); else if (extra == 8) { len = 0; for (byte x : ext) len = (len << 8) | (x & 0xff); }
        byte[] mask = (second & 0x80) != 0 ? in.readNBytes(4) : new byte[0];
        byte[] payload = in.readNBytes((int) len);
        ByteArrayOutputStream b = new ByteArrayOutputStream(); b.write(first); b.write(second); b.write(ext); b.write(mask); b.write(payload);
        return b.toByteArray();
    }
    static String unmask(byte[] frame) {
        int second = frame[1] & 0xff; long len = second & 0x7f; int extra = len == 126 ? 2 : len == 127 ? 8 : 0; int at = 2 + extra;
        byte[] mask = Arrays.copyOfRange(frame, at, at + 4); byte[] p = Arrays.copyOfRange(frame, at + 4, frame.length);
        for (int i = 0; i < p.length; i++) p[i] ^= mask[i & 3];
        return new String(p, StandardCharsets.UTF_8);
    }
    static String readMasked(InputStream in) throws IOException {
        byte[] f = readFrame(in); check((f[1] & 0x80) != 0 && (f[0] & 0x0f) == 1, "client frames are masked text"); return unmask(f);
    }
    static void sendText(OutputStream out, String text, int first) throws IOException {
        byte[] p = text.getBytes(StandardCharsets.UTF_8); out.write(first);
        if (p.length < 126) out.write(p.length); else if (p.length < 65536) { out.write(126); out.write(p.length >>> 8); out.write(p.length); }
        else { out.write(127); for (int s = 56; s >= 0; s -= 8) out.write((int) ((long) p.length >>> s)); }
        out.write(p); out.flush();
    }
}
