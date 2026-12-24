import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.media.Image;
import android.media.ImageReader;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Surface;

import com.amazonaws.ivs.player.Cue;
import com.amazonaws.ivs.player.Player;
import com.amazonaws.ivs.player.PlayerException;
import com.amazonaws.ivs.player.Quality;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

/**
 * Plays ad breaks with the patched app's own IVS player and "Avoid stitched ads" in between. A local server plays a
 * recorded live channel (record_ad_player.py) again in real time, with a break stitched in the way Twitch does it
 * (measured 2026-12-22), and stands in for Twitch when Lurk asks for a picture-by-picture session. Each scenario
 * watches what the player shows and which cues it hands the app, which starts its ad mode for "twitch-stitched-ad" and
 * leaves it only for a "twitch-stream-source" cue that says "live".
 * CLASSPATH=probe.jar:patched.apk app_process -Djava.library.path=LIBS / AdPlayerProbe RECORDING [scenario...]
 */
public final class AdPlayerProbe {
    private static final String TWITCH = "io.github.jordanwoodson.extension.shared.twitch.";
    private static final String BACKUP = TWITCH + "TwitchBackupStream";
    private static final String IVS = "com.amazonaws.ivs.player.";
    private static final long SEGMENT_MS = 2000;
    private static final int WINDOW = 15;
    private static final Map<String, Object> switches = new HashMap<>();
    private static File recording;
    private static final Map<String, List<Item>> tracks = new HashMap<>();
    private static JSONObject sizes;
    private static int port;
    private static Scenario now;

    private static final class Item {
        final long time;
        final double length;
        final String title;
        final String init;
        final String file;

        Item(JSONObject json) throws Exception {
            time = parse(json.getString("time"));
            length = json.getDouble("length");
            title = json.getString("title");
            init = json.isNull("init") ? null : json.getString("init");
            file = json.getString("file");
        }
    }

    // The simulated broadcast ---------------------------------------------------------------------

    /** One playing of the recording: when it started, where its breaks are and what Lurk's requests get. */
    private static class Scenario {
        final String name;
        final long started = SystemClock.elapsedRealtime();
        /** Live segments already out when it starts. */
        final int head = 8;
        /** Breaks of the player's own session: first replaced live segment and number of ad segments. */
        int[][] breaks = {{14, 6}};
        /** Whether picture-by-picture sessions can be had, from which segment on. */
        int backupFrom = 0;
        /** How many segments earlier than the player's own window a picture-by-picture playlist starts. */
        int backupEarlier = 0;
        /** Whether a picture-by-picture playlist carries the break's cues without its ads. */
        boolean backupCues = false;
        /** The segment from which on the picture-by-picture stream has the break's ads too. */
        int backupAdsFrom = Integer.MAX_VALUE;
        final List<String> events = Collections.synchronizedList(new ArrayList<>());
        final Set<String> asked = Collections.synchronizedSet(new java.util.TreeSet<>());

        Scenario(String name) { this.name = name; }

        /** Called ten times a second while it plays. */
        void tick(Object player) throws Exception { }

        long elapsed() { return SystemClock.elapsedRealtime() - started; }

        /** The newest segment that is out. */
        int edge() { return head + (int) (elapsed() / SEGMENT_MS); }

        int[] breakAt(int index) {
            for (int[] each : breaks) if (index >= each[0] && index < each[0] + each[1]) return each;
            return null;
        }

        /** The break that segment [index] of [track]'s stream is in, or null. */
        int[] adsAt(String track, int index) {
            int[] in = breakAt(index);
            if (in == null || !track.equals("backup")) return in;
            return index < backupAdsFrom ? null : new int[]{Math.max(in[0], backupAdsFrom), in[0] + in[1] - Math.max(in[0], backupAdsFrom)};
        }

        void event(String what) {
            String line = String.format(Locale.ROOT, "%5.1f %s", elapsed() / 1000.0, what);
            events.add(line);
            System.out.println("    " + line);
        }
    }

    private static long parse(String value) throws Exception {
        return new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSX", Locale.ROOT).parse(value).getTime();
    }

    private static String time(long ms) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ROOT);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.format(new Date(ms));
    }

    /** The recorded segment at [index] of [track], or during a break of the own session the ad in its place. */
    private static Item item(String track, int index) {
        List<Item> live = tracks.get(track + "-live");
        int[] in = now.adsAt(track, index);
        if (in == null) return index < live.size() ? live.get(index) : null;
        return tracks.get(track + "-ads").get(index - in[0]);
    }

    private static String cues(String track, int index) {
        int[] in = track.equals("backup") && !now.backupCues ? now.adsAt(track, index) : now.breakAt(index);
        long at = tracks.get("main-live").get(0).time + index * SEGMENT_MS;
        String id = "-" + at / 1000;
        if (in == null) {
            return "#EXT-X-DATERANGE:ID=\"source" + id + "\",CLASS=\"twitch-stream-source\",START-DATE=\"" + time(at)
                + "\",END-ON-NEXT=YES,X-TV-TWITCH-STREAM-SOURCE=\"live\"\n";
        }
        return "#EXT-X-DATERANGE:ID=\"stitched-ad" + id + "\",CLASS=\"twitch-stitched-ad\",START-DATE=\"" + time(at)
            + "\",DURATION=" + in[1] * 2 + ".0,X-TV-TWITCH-AD-ROLL-TYPE=\"MIDROLL\",X-TV-TWITCH-AD-POD-LENGTH=\"1\",X-TV-TWITCH-AD-POD-POSITION=\"0\"\n"
            + "#EXT-X-DATERANGE:ID=\"source" + id + "\",CLASS=\"twitch-stream-source\",START-DATE=\"" + time(at)
            + "\",END-ON-NEXT=YES,X-TV-TWITCH-STREAM-SOURCE=\"DCM|1\"\n"
            + "#EXT-X-DATERANGE:ID=\"quartile" + id + "-0\",CLASS=\"twitch-ad-quartile\",START-DATE=\"" + time(at)
            + "\",DURATION=2.002,X-TV-TWITCH-AD-QUARTILE=\"0\"\n";
    }

    private static String url(String file) { return "http://127.0.0.1:" + port + "/" + file; }

    /** A session's media playlist right now, as Twitch writes it. */
    private static String playlist(String track, int firstNumber) {
        boolean backup = track.equals("backup");
        int edge = Math.min(now.edge(), tracks.get(track + "-live").size() - 3);
        int start = Math.max(0, edge - WINDOW + 1 - (backup ? now.backupEarlier : 0));
        // Ads stay listed until a whole window of the stream follows them.
        int[] top = now.adsAt(track, start);
        if (top != null) start = top[0];
        StringBuilder out = new StringBuilder("#EXTM3U\n#EXT-X-VERSION:6\n#EXT-X-TARGETDURATION:5\n");
        out.append("#EXT-X-MEDIA-SEQUENCE:").append(firstNumber + start).append('\n');
        out.append("#EXT-X-TWITCH-ELAPSED-SECS:").append(1000 + start * 2).append(".000\n");
        // Where the source of the first segment began: Twitch keeps listing that cue.
        int since = start;
        while (since > 0 && (now.adsAt(track, since) == null) == (now.adsAt(track, since - 1) == null)) since--;
        String init = null;
        for (int i = start; i <= edge + 2; i++) {
            Item item = item(track, i);
            boolean change = i > 0 && (now.adsAt(track, i) == null) != (now.adsAt(track, i - 1) == null);
            // Twitch lists no prefetch of an ad but the first one.
            if (i > edge && now.adsAt(track, i) != null && !change) break;
            if (i == start) out.append(cues(track, backup && now.backupCues ? 0 : since));
            else if (change) out.append(cues(track, i));
            else if (backup && now.backupCues && now.breakAt(i) != null && now.breakAt(i - 1) == null) out.append(cues(track, i));
            if (change) out.append("#EXT-X-DISCONTINUITY\n");
            if (item.init != null && (i == start || change || !item.init.equals(init))) {
                out.append("#EXT-X-MAP:URI=\"").append(url(item.init)).append("\"\n");
            }
            init = item.init;
            long at = tracks.get("main-live").get(0).time + i * SEGMENT_MS;
            // The address names its place, so that the server can hold a prefetched one back until it is out.
            String address = url(item.file) + "?i=" + i + "&t=" + track;
            if (i > edge) {
                out.append("#EXT-X-TWITCH-PREFETCH:").append(address).append('\n');
            } else {
                out.append("#EXT-X-PROGRAM-DATE-TIME:").append(time(at)).append('\n');
                out.append(String.format(Locale.ROOT, "#EXTINF:%.3f,%s\n", item.length, item.title)).append(address).append('\n');
            }
        }
        return out.toString();
    }

    private static String master(boolean backup) throws Exception {
        StringBuilder out = new StringBuilder("#EXTM3U\n#EXT-X-SESSION-DATA:DATA-ID=\"NODE\",VALUE=\"probe\"\n");
        for (String track : backup ? new String[]{"backup"} : new String[]{"main", "low"}) {
            int height = sizes.getInt(track);
            out.append("#EXT-X-STREAM-INF:BANDWIDTH=").append(track.equals("main") ? 1400000 : 300000 + height)
                .append(",RESOLUTION=").append(height * 16 / 9).append('x').append(height)
                .append(",CODECS=\"avc1.4D401F,mp4a.40.2\",FRAME-RATE=30.000,STABLE-VARIANT-ID=\"").append(height)
                .append("p30\",IVS-NAME=\"").append(height).append("p\",IVS-VARIANT-SOURCE=\"transcode\"\n")
                .append(url(track + ".m3u8")).append('\n');
        }
        return out.toString();
    }

    // The server ----------------------------------------------------------------------------------

    private static byte[] answer(String path) throws Exception {
        int query = path.indexOf('?');
        String file = path.substring(1, query < 0 ? path.length() : query);
        if (file.equals("stream.m3u8")) return master(false).getBytes(StandardCharsets.UTF_8);
        if (file.equals("main.m3u8") || file.equals("low.m3u8")) {
            return playlist(file.substring(0, file.indexOf('.')), 100).getBytes(StandardCharsets.UTF_8);
        }
        if (file.equals("backup.m3u8")) return playlist("backup", 5000).getBytes(StandardCharsets.UTF_8);
        if (query >= 0) {
            String[] values = path.substring(query + 1).split("[=&]");
            int index = Integer.parseInt(values[1]);
            now.asked.add(values[3] + " " + index + (now.adsAt(values[3], index) != null ? " ad" : ""));
            for (Scenario playing = now; playing == now && index > now.edge(); ) Thread.sleep(50);
        }
        return Files.readAllBytes(new File(recording, new File(file).getName()).toPath());
    }

    private static void serve() throws IOException {
        ServerSocket server = new ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"));
        port = server.getLocalPort();
        Thread accept = new Thread(() -> {
            while (true) {
                try {
                    Socket socket = server.accept();
                    Thread thread = new Thread(() -> {
                        try (Socket open = socket) {
                            BufferedReader in = new BufferedReader(new InputStreamReader(open.getInputStream(), StandardCharsets.ISO_8859_1));
                            for (String line; (line = in.readLine()) != null; ) {
                                String path = line.split(" ")[1];
                                while (!(line = in.readLine()).isEmpty()) { /* Headers don't matter here. */ }
                                byte[] body = answer(path);
                                OutputStream out = open.getOutputStream();
                                out.write(("HTTP/1.1 200 OK\r\nContent-Type: " + (path.contains(".m3u8")
                                    ? "application/vnd.apple.mpegurl" : "application/octet-stream") + "\r\nContent-Length: "
                                    + body.length + "\r\n\r\n").getBytes(StandardCharsets.ISO_8859_1));
                                out.write(body);
                                out.flush();
                            }
                        } catch (Exception closed) { /* The player drops connections it no longer needs. */ }
                    });
                    thread.setDaemon(true);
                    thread.start();
                } catch (IOException e) {
                    return;
                }
            }
        });
        accept.setDaemon(true);
        accept.start();
    }

    /** What Lurk's own requests get: a token that names the player type, that session's master, the local playlists. */
    private static Object lurkRequest(Object request, Class<?> response) throws Throwable {
        String url = (String) request.getClass().getField("url").get(request);
        byte[] body = (byte[]) request.getClass().getField("body").get(request);
        int status = 200;
        String text;
        if (url.startsWith("https://gql.twitch.tv/")) {
            boolean backup = new String(body, StandardCharsets.UTF_8).contains("picture-by-picture");
            text = new JSONObject().put("data", new JSONObject().put("streamPlaybackAccessToken", new JSONObject()
                .put("value", token(backup ? "picture-by-picture" : "mobile_player")).put("signature", "s"))).toString();
        } else if (url.startsWith("https://usher.ttvnw.net/")) {
            boolean backup = Uri.parse(url).getQueryParameter("token").contains("picture-by-picture");
            if (backup && now.edge() < now.backupFrom) {
                status = 403;
                text = "";
            } else {
                text = master(backup);
            }
            now.event("Lurk opens a " + (backup ? "picture-by-picture" : "new") + " session: " + status);
        } else {
            text = new String(answer(url.substring(("http://127.0.0.1:" + port).length())), StandardCharsets.UTF_8);
        }
        return response.getConstructor(int.class, java.io.InputStream.class).newInstance(status,
            new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
    }

    private static String token(String type) throws Exception {
        return new JSONObject().put("expires", System.currentTimeMillis() / 1000 + 3600).put("platform", "android")
            .put("player_type", type).toString();
    }

    // The app's side ------------------------------------------------------------------------------

    private static void set(Class<?> type, String name, Object value) throws Exception {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        field.set(null, value);
    }

    private static Method method(Class<?> type, String name, Class<?>... parameters) throws Exception {
        Method method = type.getDeclaredMethod(name, parameters);
        method.setAccessible(true);
        return method;
    }

    private static Context context() throws Exception {
        Class<?> activityThread = Class.forName("android.app.ActivityThread");
        Object thread = activityThread.getMethod("systemMain").invoke(null);
        Context system = (Context) activityThread.getMethod("getSystemContext").invoke(thread);
        // The shell's own package: the one this process may act as.
        Context shell = new ContextWrapper(system.createPackageContext("com.android.shell", 0)) {
            @Override public Context getApplicationContext() { return this; }
            @Override public String getOpPackageName() { return "com.android.shell"; }
            @Override public android.content.AttributionSource getAttributionSource() {
                return new android.content.AttributionSource.Builder(android.os.Process.myUid()).setPackageName("com.android.shell").build();
            }
            @Override public Object getSystemService(String name) {
                // Services otherwise name the package of the context they were made with, the system's.
                Object service = super.getSystemService(name);
                for (Class<?> type = service == null ? null : service.getClass(); type != null; type = type.getSuperclass()) {
                    try {
                        Field field = type.getDeclaredField("mContext");
                        field.setAccessible(true);
                        field.set(service, this);
                    } catch (ReflectiveOperationException | RuntimeException none) { /* It keeps none. */ }
                }
                return service;
            }
        };
        // Audio output asks the process's application who it is.
        android.app.Application application = new android.app.Application();
        Method attach = ContextWrapper.class.getDeclaredMethod("attachBaseContext", Context.class);
        attach.setAccessible(true);
        attach.invoke(application, shell);
        Field initial = activityThread.getDeclaredField("mInitialApplication");
        initial.setAccessible(true);
        initial.set(thread, application);
        return shell;
    }

    private static void settings(Context context) throws Exception {
        SharedPreferences preferences = (SharedPreferences) Proxy.newProxyInstance(
            SharedPreferences.class.getClassLoader(), new Class<?>[]{SharedPreferences.class},
            (proxy, method, values) -> {
                if (method.getName().equals("getBoolean") || method.getName().equals("getString")) {
                    return switches.getOrDefault((String) values[0], values[1]);
                }
                throw new UnsupportedOperationException(method.getName());
            });
        set(Class.forName("io.github.jordanwoodson.extension.shared.settings.Settings"), "context", new ContextWrapper(context) {
            @Override public Context getApplicationContext() { return this; }
            @Override public SharedPreferences getSharedPreferences(String name, int mode) { return preferences; }
        });
        Class<?> http = Class.forName("io.github.jordanwoodson.extension.shared.LurkHttp");
        Class<?> exchange = Class.forName(http.getName() + "$Exchange");
        Class<?> response = Class.forName(http.getName() + "$Response");
        http.getField("exchange").set(null, Proxy.newProxyInstance(exchange.getClassLoader(), new Class<?>[]{exchange},
            (proxy, method, values) -> method.getDeclaringClass() == Object.class ? "exchange" : lurkRequest(values[0], response)));
    }

    /** What the app would show: Twitch's ad mode, the picture's height, and how the video moves. */
    private static final class Watch extends Player.Listener {
        volatile Object player;
        /** Ads the player started to show, by its cues, while the sound was on half a second later. */
        int loud;
        /** Times the sound came back while the app was still told that an ad plays. */
        int early;
        boolean mutedAtEnd;
        boolean adMode;
        int adStarts;
        int height;
        String error;
        int rebuffers;
        volatile int frames;
        volatile long lastFrame;

        @Override public void onCue(Cue cue) { }

        /** What Twitch's native player listens to. */
        @Override public void onMetadata(String kind, ByteBuffer data) {
            if (!kind.equals("text/json")) return;
            try {
                JSONObject json = new JSONObject(StandardCharsets.UTF_8.decode(data).toString());
                String type = json.optString("CLASS");
                if (type.equals("twitch-stitched-ad")) {
                    adMode = true;
                    adStarts++;
                    now.event("cue: ad starts (" + json.optString("START-DATE").substring(14, 19) + ")");
                    if (switches.get("mute_stitched_ads") == Boolean.TRUE) main.postDelayed(() -> {
                        try {
                            if (adMode && !(boolean) call(player, "isMuted")) loud++;
                        } catch (Exception e) { throw new RuntimeException(e); }
                    }, 500);
                } else if (type.equals("twitch-stream-source")) {
                    String source = json.optString("X-TV-TWITCH-STREAM-SOURCE");
                    if (source.equals("live")) adMode = false;
                    now.event("cue: source " + source + " (" + json.optString("START-DATE").substring(14, 19) + ")");
                }
                method(Class.forName(TWITCH + "TwitchAds"), "onNativeCue", Object.class, JSONObject.class).invoke(null, player, json);
            } catch (org.json.JSONException other) { /* Not one of Twitch's. */
            } catch (Exception e) { throw new RuntimeException(e); }
        }

        @Override public void onDurationChanged(long duration) { }
        @Override public void onError(PlayerException e) { error = String.valueOf(e); now.event("error: " + e); }
        @Override public void onQualityChanged(Quality quality) { now.event("quality " + quality.getName()); }
        @Override public void onRebuffering() { rebuffers++; now.event("rebuffering"); }
        @Override public void onSeekCompleted(long position) { }
        @Override public void onStateChanged(Player.State state) { now.event("state " + state); }
        @Override public void onVideoSizeChanged(int width, int size) { height = size; now.event("picture " + width + "x" + size); }
    }

    private static Object call(Object owner, String name, Object... values) throws Exception {
        for (Method method : owner.getClass().getMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (!method.getName().equals(name) || types.length != values.length) continue;
            boolean fits = true;
            for (int i = 0; i < types.length; i++) fits &= types[i].isPrimitive() || values[i] == null || types[i].isInstance(values[i]);
            if (!fits) continue;
            method.setAccessible(true);
            return method.invoke(owner, values);
        }
        throw new NoSuchMethodException(name);
    }

    private static Context app;
    private static Handler main;

    private interface Task { void run() throws Exception; }

    private static void onMain(Task task) throws Exception {
        java.util.concurrent.FutureTask<Void> future = new java.util.concurrent.FutureTask<>(() -> { task.run(); return null; });
        main.post(future);
        future.get();
    }

    /** What Lurk's side of the stream is on: its own session, picture-by-picture or a returned one. */
    private static String lurkSource() throws Exception {
        Object known = ((Map<?, ?>) field(Class.forName(BACKUP), null, "media")).get(url("main.m3u8"));
        Object stream = field(known.getClass(), known, "stream");
        Object current = field(stream.getClass(), stream, "current");
        if ((boolean) field(current.getClass(), current, "backup")) return "picture-by-picture";
        return current == field(stream.getClass(), stream, "own") ? "own" : "returned";
    }

    /** Lets Lurk ask again at once after a refusal: it normally waits 15 s, longer than these breaks. */
    private static void retryNow() throws Exception {
        Object known = ((Map<?, ?>) field(Class.forName(BACKUP), null, "media")).get(url("main.m3u8"));
        Object stream = field(known.getClass(), known, "stream");
        Field after = stream.getClass().getDeclaredField("retryAfter");
        after.setAccessible(true);
        after.setLong(stream, 0);
    }

        private static Object field(Class<?> type, Object owner, String name) throws Exception {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(owner);
    }

    private static Watch play(Scenario scenario, int untilSegment, String startQuality) throws Exception {
        System.out.println("  " + scenario.name);
        now = scenario;
        method(Class.forName(BACKUP), "onMaster", String.class, String.class).invoke(null,
            "https://usher.ttvnw.net/api/channel/hls/probe.m3u8?allow_source=true&token=" + Uri.encode(token("mobile_player")) + "&sig=s",
            master(false));
        Watch watch = new Watch();
        HandlerThread frames = new HandlerThread("frames");
        frames.start();
        ImageReader reader = ImageReader.newInstance(1280, 720, android.graphics.ImageFormat.PRIVATE, 4);
        reader.setOnImageAvailableListener(source -> {
            Image image = source.acquireLatestImage();
            if (image == null) return;
            image.close();
            watch.frames++;
            watch.lastFrame = SystemClock.elapsedRealtime();
        }, new Handler(frames.getLooper()));
        Object[] player = new Object[1];
        onMain(() -> {
            // The session options Twitch's native player builds it with.
            Object session = Class.forName(IVS + "SessionConfig").getConstructor().newInstance();
            call(session, "setLiveCatchUpSpeedUpEnabled", true);
            call(session, "setSuppressSegmentMetadataCue", false);
            call(session, "setSendTwitchEvents", true);
            Object builder = Class.forName(IVS + "MediaPlayer$Builder").getConstructor(Context.class).newInstance(app);
            call(builder, "sessionConfig", session);
            player[0] = call(builder, "build");
            watch.player = player[0];
            call(player[0], "addListener", watch);
            call(player[0], "setLiveLowLatencyEnabled", true);
            call(player[0], "setSurface", reader.getSurface());
            call(player[0], "load", Uri.parse(url("stream.m3u8")));
            call(player[0], "play");
        });
        String source = "own";
        String wanted = startQuality;
        boolean silent = false;
        while (now.edge() < untilSegment) {
            Thread.sleep(100);
            boolean[] muted = new boolean[1];
            onMain(() -> muted[0] = (boolean) call(player[0], "isMuted"));
            if (muted[0] != silent) {
                now.event((silent = muted[0]) ? "muted" : "sound on");
                if (!silent && watch.adMode) watch.early++;
            }
            String current = lurkSource();
            if (!current.equals(source)) now.event("Lurk serves: " + (source = current));
            if (wanted != null) {
                String name = wanted;
                boolean[] done = new boolean[1];
                onMain(() -> {
                    for (Object quality : (Set<?>) call(player[0], "getQualities")) {
                        if (!((Quality) quality).getName().equals(name)) continue;
                        call(player[0], "setAutoQualityMode", false);
                        call(player[0], "setQuality", quality);
                        done[0] = true;
                    }
                });
                if (done[0]) wanted = null;
            }
            scenario.tick(player[0]);
        }
        int before = watch.frames;
        long[] position = new long[2];
        onMain(() -> position[0] = (long) call(player[0], "getPosition"));
        Thread.sleep(3000);
        onMain(() -> {
            position[1] = (long) call(player[0], "getPosition");
            watch.mutedAtEnd = (boolean) call(player[0], "isMuted");
        });
        now.event("at the end: " + (watch.frames - before) + " pictures and " + (position[1] - position[0]) + " ms in 3 s, picture "
            + watch.height + "p, ad mode " + watch.adMode + ", Lurk serves " + lurkSource());
        watch.frames -= before;
        onMain(() -> call(player[0], "release"));
        reader.close();
        frames.quit();
        return watch;
    }

    // Scenarios -----------------------------------------------------------------------------------

    private static int failures;

    private static void check(boolean condition, String message) {
        if (condition) return;
        failures++;
        System.out.println("    FAILED: " + message);
    }

    /** The player is on the stream at its own size, moving, and the app isn't left in its ad mode. */
    private static void rejoined(Watch watch, String track) throws Exception {
        check(watch.error == null, "The player must not fail: " + watch.error);
        check(!watch.adMode, "The app must not stay in its ad mode");
        check(watch.height == sizes.getInt(track), "The picture must be the stream's " + sizes.getInt(track) + "p, not " + watch.height + "p");
        check(watch.frames >= 30, "The picture must move, " + watch.frames + " new ones in 3 s");
    }

    private static boolean ads(Scenario scenario) {
        int ads = 0;
        // Twitch announces the first ad as the segment after next, so the player may have it before Lurk can know.
        for (String asked : scenario.asked) if (asked.endsWith(" ad") && !asked.endsWith(" " + scenario.breaks[0][0] + " ad")) ads++;
        return ads > 0;
    }

    private interface Check { void run() throws Exception; }

    private static void scenario(String[] wanted, String name, Check check) throws Exception {
        if (wanted.length > 1 && !List.of(wanted).subList(1, wanted.length).contains(name)) return;
        int before = failures;
        check.run();
        System.out.println((failures == before ? "ok   " : "FAIL ") + name);
    }

    public static void main(String[] args) throws Exception {
        Looper.prepareMainLooper();
        main = new Handler(Looper.getMainLooper());
        recording = new File(args[0]);
        JSONObject manifest = new JSONObject(new String(Files.readAllBytes(new File(recording, "manifest.json").toPath()), StandardCharsets.UTF_8));
        sizes = manifest.getJSONObject("sizes");
        JSONObject listed = manifest.getJSONObject("tracks");
        long start = 0;
        for (String track : new String[]{"main", "low", "backup"}) {
            start = Math.max(start, parse(listed.getJSONArray(track + "-live").getJSONObject(0).getString("time")));
        }
        for (String track : new String[]{"main", "low", "backup"}) {
            for (String kind : new String[]{"-live", "-ads"}) {
                List<Item> items = new ArrayList<>();
                JSONArray json = listed.getJSONArray(track + kind);
                for (int i = 0; i < json.length(); i++) {
                    Item item = new Item(json.getJSONObject(i));
                    if (kind.equals("-ads") || item.time >= start) items.add(item);
                }
                tracks.put(track + kind, items);
            }
        }
        app = context();
        settings(app);
        serve();
        Thread run = new Thread(() -> {
            int code = 1;
            try {
                run(args);
                code = failures == 0 ? 0 : 1;
                System.out.println(failures == 0 ? "PASS: the app's own player through every break" : "FAILED: " + failures + " check(s)");
            } catch (Throwable e) {
                (e instanceof InvocationTargetException ? e.getCause() : e).printStackTrace(System.out);
            }
            System.out.flush();
            System.exit(code);
        });
        run.start();
        Looper.loop();
    }

    private static void run(String[] args) throws Exception {
        String own = sizes.getInt("main") + "p", low = sizes.getInt("low") + "p";
        scenario(args, "off", () -> {
            switches.put("avoid_stitched_ads", false);
            Scenario plain = new Scenario("Off: Twitch's own break, for comparison");
            // Lurk doesn't track a stream that starts while the switch is off.
            Watch watch = play(plain, 34, own);
            check(watch.adStarts > 0 && ads(plain), "The break must play");
            rejoined(watch, "main");
        });
        switches.put("avoid_stitched_ads", true);
        scenario(args, "break", () -> {
            Scenario plain = new Scenario("A break, announced one playlist ahead with the first ad as a prefetch");
            Watch watch = play(plain, 34, own);
            check(!ads(plain), "No ad may be fetched: " + plain.asked);
            rejoined(watch, "main");
        });
        scenario(args, "late", () -> {
            Scenario late = new Scenario("Picture-by-picture only from the middle of the break: the ad has started by then") {
                @Override void tick(Object player) throws Exception { if (edge() >= backupFrom && edge() < 20) retryNow(); }
            };
            late.backupFrom = 17;
            Watch watch = play(late, 34, own);
            check(watch.adStarts > 0, "The ad must have started");
            rejoined(watch, "main");
        });
        scenario(args, "earlier", () -> {
            Scenario earlier = new Scenario("A picture-by-picture playlist that starts earlier than the player's own");
            earlier.breaks = new int[][]{{20, 6}};
            earlier.backupEarlier = 3;
            rejoined(play(earlier, 38, own), "main");
        });
        scenario(args, "cues", () -> {
            Scenario cues = new Scenario("A picture-by-picture playlist that lists the break's cues");
            cues.backupCues = true;
            Watch watch = play(cues, 34, own);
            check(watch.adStarts <= 1, "Its cues must not start the ad mode, " + watch.adStarts + " starts");
            rejoined(watch, "main");
        });
        scenario(args, "joined", () -> {
            switches.put("mute_stitched_ads", true);
            Scenario joined = new Scenario("A picture-by-picture stream that gets the break's ads two segments in");
            joined.breaks = new int[][]{{14, 9}};
            joined.backupAdsFrom = 16;
            Watch watch = play(joined, 38, own);
            switches.remove("mute_stitched_ads");
            check(joined.asked.contains("backup 15") && joined.asked.contains("backup 17 ad"), "The ads must be in the small picture: " + joined.asked);
            check(watch.adStarts > 0 && watch.loud == 0, "The app must know about the ad, and Mute live ads mute it");
            check(!watch.mutedAtEnd && watch.early == 0, "The sound must be back with the stream, not before");
            rejoined(watch, "main");
        });
        scenario(args, "quality", () -> {
            Scenario quality = new Scenario("Another quality right after a break that played") {
                boolean asked;
                @Override void tick(Object player) throws Exception {
                    if (asked || edge() < 23) return;
                    asked = true;
                    backupFrom = 0;
                    retryNow();
                    event("another quality: " + low);
                    onMain(() -> {
                        for (Object each : (Set<?>) call(player, "getQualities")) {
                            if (((Quality) each).getName().equals(low)) call(player, "setQuality", each);
                        }
                    });
                }
            };
            quality.backupFrom = 999;
            Watch watch = play(quality, 38, own);
            check(quality.events.stream().noneMatch(e -> e.contains("Lurk serves: picture")), "Ads that are over must not open a picture-by-picture session");
            rejoined(watch, "low");
        });
        scenario(args, "returned", () -> {
            Scenario quality = new Scenario("Another quality right after Lurk's return to the stream") {
                boolean asked;
                @Override void tick(Object player) throws Exception {
                    if (asked || !lurkSource().equals("returned")) return;
                    asked = true;
                    event("another quality: " + low);
                    onMain(() -> {
                        for (Object each : (Set<?>) call(player, "getQualities")) {
                            if (((Quality) each).getName().equals(low)) call(player, "setQuality", each);
                        }
                    });
                }
            };
            Watch watch = play(quality, 38, own);
            check(!ads(quality), "No ad may be fetched: " + quality.asked);
            rejoined(watch, "low");
        });
        scenario(args, "twice", () -> {
            Scenario twice = new Scenario("Two breaks, the second soon after the first");
            twice.breaks = new int[][]{{14, 5}, {25, 5}};
            Watch watch = play(twice, 40, own);
            rejoined(watch, "main");
        });
    }
}
