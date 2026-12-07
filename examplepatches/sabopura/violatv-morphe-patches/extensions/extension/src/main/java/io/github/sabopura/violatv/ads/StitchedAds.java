package io.github.sabopura.violatv.ads;

import android.util.Log;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Totals;
import io.github.sabopura.violatv.core.Trace;

/**
 * Feature A1. Twitch puts some ads into the stream itself: the player's own session gets ad segments in
 * place of the stream's. The player (Amazon IVS) reads every playlist through one consumer of HTTP bodies.
 * While the switch is on, when a stream's playlist brings ad segments, ViolaTV opens a second session of
 * the same stream for a player type that gets no ads (one that keeps the full picture first), and serves
 * the player that session's segments instead, under the stream's own segment numbers, until the player's
 * session is back to the stream. The player's own session, its account and its watch reports are left as
 * they are; the second session asks for no account, and the cues naming it are not served.
 */
public final class StitchedAds {
    private static final int FEATURE = Features.ADS_STITCHED;
    /** Twitch's Android app's public client ID, which the second session's request names (and the player features' GQL asks). */
    static final String CLIENT_ID = "kd1unb4b3q4t58fwlpcbzcbnm76a8fp";
    public static final String GQL = "https://gql.twitch.tv/gql";
    /** Player types Twitch serves without ads: the first keeps the full picture, the second is 360p at most. */
    static final String[] BACKUP_TYPES = {"mobile_feed", "picture-by-picture"};
    static final int TIMEOUT_MILLIS = 3000;
    /** The longest one answer may take to come whole: a slow trickle resets the read timeout with each piece (QA 1.1.0, Q6-V6). */
    static long totalMillis = 10_000;
    /** The most bytes read of one answer, or of a zipped body once unzipped: a playlist or a token is a few kB. */
    static final int MOST = 1 << 20;
    /** After no second session could be had, how long until one is asked for again. */
    static final long REST_MILLIS = 30_000;
    /**
     * The most time opening the second session may hold the stream's playlist, over every type tried: on a slow
     * network the token and the master, one after another for each type, held it near 24 seconds and the stream
     * stalled, worse than the ads (QA 1.1.0, Q6-R3-20). Past it the ads play, and the session is tried again after
     * [REST_MILLIS]. A playlist refreshes every two seconds or so; a low-latency buffer holds a few.
     */
    static long openMillis = 5_000;
    private static final int CHUNK = 16 * 1024;
    /** Renditions kept: several streams' (a stream has up to about ten), as the views watched together open. */
    private static final int KEPT = 128;
    /** How long after the last playlist served from another session a break counts as avoided. */
    static final long AVOIDING_MILLIS = 10_000;
    /** When a playlist was last served from another session (0: never). */
    static volatile long avoidedAt;
    /**
     * When a break was last avoided on each channel (by the user name its usher address has). The ad notice (A9) names
     * its channel, so another player's avoided break (multiview's, say) doesn't hide the line of an ad that plays.
     */
    static final Map<String, Long> AVOIDED_ON = Collections.synchronizedMap(new HashMap<>());

    /** The renditions of the streams the player opened, by their media playlist's address, the oldest let go first. */
    static final Map<String, Rendition> RENDITIONS = Collections.synchronizedMap(new LinkedHashMap<String, Rendition>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Rendition> eldest) {
            return size() > KEPT;
        }
    });

    /** One stream as the player opened it: its channel, its master playlist's address, and the second session once open. */
    static final class Stream {
        final String channel;
        final String master;
        volatile Backup backup;
        volatile long restUntil;
        /** Player types whose session brought ads too this time. */
        final Set<String> refused = Collections.synchronizedSet(new java.util.HashSet<>());

        Stream(String channel, String master) {
            this.channel = channel;
            this.master = master;
        }
    }

    /** A second session of a stream: its player type and its renditions. */
    static final class Backup {
        final String type;
        final Master master;

        Backup(String type, Master master) {
            this.type = type;
            this.master = master;
        }
    }

    /** One rendition the player plays, and what it has been served. */
    static final class Rendition {
        final Stream stream;
        final Master.Variant variant;
        /** Once another session's segments were served, every playlist is served renumbered. */
        boolean renumbered;
        boolean inBreak;
        long served = -1;
        long first = -1;
        int height;
        /** Whether the ads now in the playlist were counted (A7), so a break counts once however often it's served. */
        boolean counted;
        /** Whether the ads now in the playlist play because the viewer supports the channel (A8), noted once a break. */
        boolean aside;
        final Set<Long> breaks = new TreeSet<>();

        Rendition(Stream stream, Master.Variant variant) {
            this.stream = stream;
            this.variant = variant;
            height = variant.height;
        }

        /** [playlist] as served: from where the player is on, with a discontinuity where the picture's size changes. */
        synchronized String serve(Playlist playlist, int size, boolean foreign) {
            renumbered = true;
            if (size != height && served >= 0) breaks.add(served + 1);
            height = size;
            boolean withoutAds = foreign || !playlist.adAfter(served);
            long from = Math.max(first, 0);
            // Ads the player already has the stream for (from the second session) are not served again.
            if (withoutAds) from = Math.max(from, playlist.lastAd() + 1);
            boolean ads = playlist.lastAd() >= 0;
            if (withoutAds && ads && !counted) Totals.add(Totals.ADS_SKIPPED);
            counted = ads;
            String text = playlist.serve(from, breaks, withoutAds, foreign);
            noteServed(playlist, from);
            return text;
        }

        /** Notes what the player got: the window from [from] on (a later window never starts before it) and its last segment. */
        synchronized void noteServed(Playlist playlist, long from) {
            for (Playlist.Segment segment : playlist.segments) {
                if (segment.sequence >= from) {
                    first = Math.max(first, segment.sequence);
                    break;
                }
            }
            served = Math.max(served, playlist.last());
        }
    }

    private StitchedAds() {
    }

    /**
     * Hook (SkipIf at the entry of IVS's body consumer): a stream's playlist is read here and handed to the
     * player as it should be served; true when it was (IVS then does nothing more with it).
     */
    public static boolean consume(Object consumer, Object callback) {
        Object request;
        String url;
        Rendition rendition;
        boolean master;
        try {
            request = field(consumer, "request");
            url = urlOf(request);
            if (url == null || !url.contains(".m3u8")) return false;
            rendition = RENDITIONS.get(url);
            boolean on = on();
            master = rendition == null && on && channelOf(url) != null;
            // Off, a playlist is left to IVS, unless the player already plays another session's numbering.
            if (rendition == null ? !master : !on && !rendition.renumbered) return false;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
        byte[] body;
        try {
            body = read(field(consumer, "provider"));
        } catch (Throwable failed) {
            fail(request, callback, failed);
            return true;
        }
        byte[] served = body;
        try {
            served = master ? opened(url, body) : played(rendition, body);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        try {
            deliver(request, callback, served);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return true;
    }

    /** The channel a master playlist's [url] is for (Twitch's usher), or null for any other address. */
    static String channelOf(String url) {
        URI uri;
        try {
            uri = new URI(url);
        } catch (URISyntaxException notAnAddress) {
            return null;
        }
        String path = uri.getPath();
        if (!"usher.ttvnw.net".equals(uri.getHost()) || path == null || !path.endsWith(".m3u8")) return null;
        int at = path.indexOf("/channel/hls/");
        return at < 0 ? null : path.substring(at + "/channel/hls/".length(), path.length() - ".m3u8".length());
    }

    /** A stream's master playlist came: its renditions are known from now on. It is served as it came. */
    static byte[] opened(String url, byte[] body) throws IOException {
        Stream stream = new Stream(channelOf(url), url);
        for (Master.Variant variant : Master.read(text(body)).variants) RENDITIONS.put(variant.url, new Rendition(stream, variant));
        return body;
    }

    /** One of a stream's media playlists came: served as it came, or another session's in place of its ads. */
    static byte[] played(Rendition rendition, byte[] body) throws IOException {
        String served = served(rendition, Playlist.read(text(body)));
        return served == null ? body : bytes(served, body);
    }

    /** The text to serve for [playlist] of [rendition], or null to serve it as it came. */
    static String served(Rendition rendition, Playlist playlist) {
        boolean ads = playlist.adAfter(rendition.served) && on();
        boolean aside = ads && Support.watches(rendition.stream.channel);
        if (aside && !rendition.aside) {
            Log.i(Guard.TAG, "stitched ads on " + rendition.stream.channel + ": a channel you support, so they play");
            Trace.note(FEATURE, "ads in the playlist of a channel you support: they play");
        }
        rendition.aside = aside;
        if (ads && !aside) {
            Playlist other = null;
            Master.Variant like = null;
            Backup backup = backupOf(rendition.stream);
            if (backup != null) {
                like = backup.master.like(rendition.variant);
                other = like == null ? null : fetchPlaylist(rendition.stream, like.url);
            }
            if (other != null && !other.hasAd()) {
                if (!rendition.inBreak) {
                    rendition.inBreak = true;
                    Log.i(Guard.TAG, "stitched ads on " + rendition.stream.channel + ": playing its " + backup.type + " session (" + like.height + "p) until they end");
                    Trace.note(FEATURE, "ads in the playlist: playing the " + backup.type + " session (" + like.height + "p) until they end");
                }
                avoided(rendition.stream.channel, System.currentTimeMillis());
                return rendition.serve(other, like.height, true);
            }
            if (other != null) {
                // This player type gets ads now too: the next one is tried at the next playlist.
                rendition.stream.refused.add(backup.type);
                Trace.note(FEATURE, "the " + backup.type + " session brings ads too; the next type is tried");
                rendition.stream.backup = null;
            }
        }
        if (rendition.inBreak) {
            rendition.inBreak = false;
            Log.i(Guard.TAG, "stitched ads on " + rendition.stream.channel + " ended: back to its own session");
        }
        if (rendition.renumbered) return rendition.serve(playlist, rendition.variant.height, false);
        rendition.noteServed(playlist, 0);
        return null;
    }

    /** Whether a break is being avoided now: a playlist was served from another session in the last [AVOIDING_MILLIS]. */
    static boolean avoiding() {
        long at = avoidedAt;
        return at > 0 && System.currentTimeMillis() - at < AVOIDING_MILLIS;
    }

    /** Whether a break of [channel]'s (a user name, any case) is being avoided now. */
    static boolean avoiding(String channel) {
        Long at = channel == null ? null : AVOIDED_ON.get(channel.toLowerCase(Locale.ROOT));
        return at != null && System.currentTimeMillis() - at < AVOIDING_MILLIS;
    }

    /** Notes that a break of [channel]'s (null when unknown) was avoided [at]; the channels long done are let go. */
    static void avoided(String channel, long at) {
        avoidedAt = at;
        if (channel == null) return;
        synchronized (AVOIDED_ON) {
            AVOIDED_ON.values().removeIf(then -> at - then >= AVOIDING_MILLIS);
            AVOIDED_ON.put(channel.toLowerCase(Locale.ROOT), at);
        }
    }

    /** The stream's second session, opened when first needed; null while none can be had. */
    static Backup backupOf(Stream stream) {
        Backup backup = stream.backup;
        if (backup != null) return backup;
        if (System.currentTimeMillis() < stream.restUntil) return null;
        long until = System.currentTimeMillis() + openMillis;
        for (String type : BACKUP_TYPES) {
            if (stream.refused.contains(type)) continue;
            if (System.currentTimeMillis() >= until) break;
            try {
                Master master = Master.read(fetchText(backupMaster(stream.master, token(stream.channel, type, until)), null, MOST, until));
                if (!master.variants.isEmpty()) {
                    stream.backup = new Backup(type, master);
                    return stream.backup;
                }
            } catch (Exception failed) {
                // This type isn't served for the channel (a subscribers-only stream, say): the next one is tried.
            }
        }
        stream.restUntil = System.currentTimeMillis() + REST_MILLIS;
        Log.i(Guard.TAG, "stitched ads on " + stream.channel + ": no session without ads could be opened, so they play");
        Trace.note(FEATURE, "no session without ads could be opened, so the ads play");
        return null;
    }

    /** A media playlist of the second session; null (and the session closed) when it can't be had. */
    static Playlist fetchPlaylist(Stream stream, String url) {
        try {
            return Playlist.read(fetchText(url, null));
        } catch (IOException failed) {
            stream.backup = null;
            return null;
        }
    }

    /** A playback token for [channel] as [type], asked for without the account by [until]: its value and signature. */
    static String[] token(String channel, String type, long until) throws IOException, org.json.JSONException {
        String query = "query { streamPlaybackAccessToken(channelName: " + org.json.JSONObject.quote(channel)
                + ", params: {platform: \"android\", playerBackend: \"mediaplayer\", playerType: " + org.json.JSONObject.quote(type) + "}) { signature value } }";
        String body = new org.json.JSONObject().put("query", query).toString();
        org.json.JSONObject token = new org.json.JSONObject(fetchText(GQL, body, MOST, until)).getJSONObject("data").getJSONObject("streamPlaybackAccessToken");
        return new String[] {token.getString("value"), token.getString("signature")};
    }

    /** The player's master playlist [address] with [token] and a session of its own. */
    static String backupMaster(String address, String[] token) throws IOException {
        int mark = address.indexOf('?');
        StringBuilder out = new StringBuilder(mark < 0 ? address : address.substring(0, mark)).append('?');
        for (String pair : mark < 0 ? new String[0] : address.substring(mark + 1).split("&")) {
            String name = pair.split("=", 2)[0];
            if (pair.isEmpty() || name.equals("token") || name.equals("sig") || name.equals("play_session_id")) continue;
            out.append(pair).append('&');
        }
        return out.append("token=").append(URLEncoder.encode(token[0], "UTF-8")).append("&sig=").append(URLEncoder.encode(token[1], "UTF-8"))
                .append("&play_session_id=").append(UUID.randomUUID().toString().replace("-", "")).toString();
    }

    /** GETs [url], or POSTs [post] (JSON) to it; the body, or an IOException for any answer but 200 or over [MOST] bytes. */
    public static String fetchText(String url, String post) throws IOException {
        return fetchText(url, post, MOST);
    }

    /** As fetchText(url, post), with an IOException for a body longer than [most] bytes, which is not read on. */
    public static String fetchText(String url, String post, int most) throws IOException {
        return fetchText(url, post, most, Long.MAX_VALUE);
    }

    /** As fetchText(url, post, most), with an IOException once it would go on past [until] (the clock's milliseconds). */
    static String fetchText(String url, String post, int most, long until) throws IOException {
        long left = until - System.currentTimeMillis();
        if (left <= 0) throw new IOException(url + ": no time left");
        int timeout = (int) Math.min(TIMEOUT_MILLIS, left);
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setConnectTimeout(timeout);
            connection.setReadTimeout(timeout);
            if (post != null) {
                connection.setRequestMethod("POST");
                connection.setDoOutput(true);
                connection.setRequestProperty("Client-ID", CLIENT_ID);
                connection.setRequestProperty("Content-Type", "application/json");
                try (OutputStream out = connection.getOutputStream()) {
                    out.write(post.getBytes(StandardCharsets.UTF_8));
                }
            }
            if (connection.getResponseCode() != 200) throw new IOException(url + " answered " + connection.getResponseCode());
            try (InputStream in = connection.getInputStream()) {
                return new String(all(in, most, Math.min(until, System.currentTimeMillis() + totalMillis)), StandardCharsets.UTF_8);
            }
        } finally {
            connection.disconnect();
        }
    }

    /** All of [in], or an IOException once it runs past [most] bytes. */
    static byte[] all(InputStream in, int most) throws IOException {
        return all(in, most, Long.MAX_VALUE);
    }

    /** All of [in], or an IOException once it runs past [most] bytes or reading it goes on past [until] (the clock's milliseconds). */
    static byte[] all(InputStream in, int most, long until) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        for (int read; (read = in.read(buffer)) > 0; ) {
            if (out.size() > most - read) throw new IOException("an answer longer than " + most + " bytes");
            if (System.currentTimeMillis() > until) throw new IOException("an answer slower than " + totalMillis + " ms");
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }

    /** A body's text, unzipped if it came zipped. */
    static String text(byte[] body) throws IOException {
        if (zipped(body)) {
            try (InputStream in = new GZIPInputStream(new ByteArrayInputStream(body))) {
                return new String(all(in, MOST), StandardCharsets.UTF_8);
            }
        }
        return new String(body, StandardCharsets.UTF_8);
    }

    /** [text] as a body, zipped if [like] came zipped. */
    static byte[] bytes(String text, byte[] like) throws IOException {
        byte[] plain = text.getBytes(StandardCharsets.UTF_8);
        if (!zipped(like)) return plain;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (OutputStream zip = new GZIPOutputStream(out)) {
            zip.write(plain);
        }
        return out.toByteArray();
    }

    static boolean zipped(byte[] body) {
        return body.length > 1 && (body[0] & 0xff) == 0x1f && (body[1] & 0xff) == 0x8b;
    }

    /**
     * The whole body, read from IVS's provider as its own consumer reads it, or an IOException past [MOST] bytes (a
     * playlist is a few kB; one larger fails as a failed request does, and IVS asks again, QA 1.1.0, Q6-V6).
     */
    static byte[] read(Object provider) throws Throwable {
        Method writeTo = method(provider.getClass().getClassLoader(), "com.amazonaws.ivs.net.ByteBufferConsumer$Provider", "writeTo", ByteBuffer.class);
        ByteBuffer buffer = ByteBuffer.allocateDirect(CHUNK);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        while (true) {
            buffer.clear();
            int read = (Integer) invoke(writeTo, provider, buffer);
            buffer.flip();
            byte[] chunk = new byte[buffer.remaining()];
            buffer.get(chunk);
            if (out.size() > MOST - chunk.length) throw new IOException("a playlist longer than " + MOST + " bytes");
            out.write(chunk);
            if (read == -1) return out.toByteArray();
        }
    }

    /** Hands IVS's callback [body] as its own consumer does, unless the request was cancelled. */
    static void deliver(Object request, Object callback, byte[] body) throws Throwable {
        Method onData = method(callback.getClass().getClassLoader(), "com.amazonaws.ivs.net.ReadCallback", "onData", ByteBuffer.class, boolean.class);
        int at = 0;
        do {
            int length = Math.min(CHUNK, body.length - at);
            ByteBuffer chunk = ByteBuffer.allocateDirect(length);
            chunk.put(body, at, length);
            chunk.flip();
            at += length;
            synchronized (lockOf(request)) {
                if (cancelled(request)) return;
                invoke(onData, callback, chunk, at >= body.length);
            }
        } while (at < body.length);
    }

    /** Tells IVS's callback the body could not be read, as its own consumer does. */
    static void fail(Object request, Object callback, Throwable failed) {
        try {
            Method onError = method(callback.getClass().getClassLoader(), "com.amazonaws.ivs.net.ReadCallback", "onError", Exception.class);
            synchronized (lockOf(request)) {
                if (!cancelled(request)) invoke(onError, callback, failed instanceof Exception ? failed : new IOException(failed));
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** A field of IVS's body consumer (private, and its types are IVS's own package's, so read by reflection; the patch checks the names). */
    static Object field(Object consumer, String name) throws ReflectiveOperationException {
        Field field = consumer.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(consumer);
    }

    static Method method(ClassLoader loader, String type, String name, Class<?>... parameters) throws ReflectiveOperationException {
        Method method = Class.forName(type, false, loader).getDeclaredMethod(name, parameters);
        method.setAccessible(true);
        return method;
    }

    /** Calls [method], passing on what it throws as itself. */
    static Object invoke(Method method, Object target, Object... arguments) throws Throwable {
        try {
            return method.invoke(target, arguments);
        } catch (InvocationTargetException thrown) {
            throw thrown.getCause();
        }
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with IVS's Request.getUrl(). */
    static String urlOf(Object request) {
        return null;
    }

    /** A bridge: the patch fills this with IVS's Request.lock(). */
    static Object lockOf(Object request) {
        return null;
    }

    /** A bridge: the patch fills this with IVS's Request.isCancelled(). */
    static boolean cancelled(Object request) {
        return false;
    }
}
