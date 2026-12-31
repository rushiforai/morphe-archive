package app.ayham.extension.music.features;

import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Fetches a song's audio file for the automix analysis: the streams come from Morphe's
 * StreamingDataRequest (the same clients the downloads use), the best audio format is read from
 * the player response, and the file is fetched in one range.
 */
public final class AudioStream {
    private static final String TAG = "AudioStream";
    /** One range is the whole file: googlevideo serves it whole (2026-12-11, playback TV_SIMPLY and visionOS links). */
    private static final long RANGE = Long.MAX_VALUE / 4;
    private static final String USER_AGENT = "com.google.android.youtube/19.47.53 (Linux; U; Android 14) gzip";
    /** Morphe 2.8.0's DOWNLOAD_CLIENTS (BaseInAppDownloadsPatch); visionOS left it: its streams stop after about a minute. */
    static final String[] CLIENTS = {
            "TV_DASH", "ANDROID_VR_DASH", "ANDROID_CREATOR", "TV_SIMPLY"
    };

    private AudioStream() {
    }

    /** The audio format picked from a player response. */
    static final class Pick {
        final int itag;
        final String url, mime;
        final long length;
        double loudnessDb = Double.NaN;
        /** Its average bitrate in kbps (field 6 is bits per second). */
        double kbps = Double.NaN;

        Pick(int itag, String url, String mime, long length) {
            this.itag = itag;
            this.url = url;
            this.mime = mime;
            this.length = length;
        }
    }

    /** A player response and the user agent of the client that got it (its urls are fetched with it). */
    static final class Source {
        final byte[] response;
        final String userAgent, from;
        /** Morphe's ClientType that got it. */
        final Object client;
        final boolean downloadClient;
        /** Whether Morphe fetched it signed in: its visitor ids are kept apart by that. */
        final boolean signedIn;
        /** When it was asked for (nanoTime). */
        long asked = System.nanoTime();

        Source(byte[] response, String userAgent, String from, Object client, boolean downloadClient, boolean signedIn) {
            this.response = response;
            this.userAgent = userAgent;
            this.from = from;
            this.client = client;
            this.downloadClient = downloadClient;
            this.signedIn = signedIn;
        }
    }

    /**
     * The song's playback streams from Morphe (the ones it already got, or fetched now as playback
     * fetches them), when they have urls; else Morphe's download clients. The playback ones are the
     * signed-in client's: a download client that asks signed out can be refused with YouTube's
     * bot check while playback still plays (2026-12-11). With "Spoof video streams" off (Morphe MicroG's
     * tokens, Morphe 2.8.0's default) playback fetches none: the download clients at once.
     */
    static Source source(String videoId) throws Exception {
        if (!spoofsStreams()) return downloadClients(videoId);
        Class<?> request = Class.forName("app.morphe.extension.shared.spoof.requests.StreamingDataRequest");
        try {
            // the playback fetch: kept in Morphe's cache, or started now with the app's headers and
            // the playback clients, and then given to the player when the song plays (one fetch)
            Object req = request.getMethod("getOrFetchRequest", String.class).invoke(null, videoId);
            Source s = req == null ? null : sourceOf(req, "playback");
            if (s != null && best(s.response) != null) return s;
            Log.i(TAG, videoId + ": " + (req == null ? "no playback streams" : "playback streams have no audio url") + ", asking the download clients");
        } catch (Throwable t) {
            Log.w(TAG, videoId + ": playback streams not read: " + t);
        }
        return downloadClients(videoId);
    }

    /** Whether Morphe's "Spoof video streams" runs (a change waits for a restart); true when it can't be read, as before 2.8.0. */
    private static boolean spoofsStreams() {
        try {
            return !Boolean.FALSE.equals(Class.forName("app.morphe.extension.shared.spoof.SpoofVideoStreamsPatch")
                    .getMethod("isSpoofingEnabled").invoke(null));
        } catch (Throwable t) {
            Log.w(TAG, "Spoof video streams not read: " + t);
            return true;
        }
    }

    private static volatile java.lang.reflect.Method setAppHeaders;

    /**
     * Injection point: start of Morphe's SpoofVideoStreamsPatch.fetchStreams, which every request of the
     * app passes. With spoofing off Morphe returns there at once; the app's own headers are kept for its
     * download clients as with it on, so they ask signed in (uploads, age-restricted songs).
     */
    public static void onAppRequest(String url, java.util.Map<String, String> headers) {
        try {
            if (headers == null || !innertube(url) || spoofsStreams()) return;
            java.lang.reflect.Method m = setAppHeaders;
            if (m == null) {
                setAppHeaders = m = Class.forName("app.morphe.extension.shared.spoof.requests.StreamingDataRequest")
                        .getMethod("setAppHeaders", java.util.Map.class);
            }
            m.invoke(null, headers);
        } catch (Throwable t) {
            Log.w(TAG, "the app's headers not kept: " + t.getClass().getSimpleName());
        }
    }

    /** YouTube's own API, the requests that carry the account (Morphe's INNERTUBE_PATH). */
    static boolean innertube(String url) {
        try {
            String path = url == null ? null : new URL(url).getPath();
            return path != null && path.startsWith("/youtubei/");
        } catch (java.net.MalformedURLException e) {
            return false;
        }
    }

    private static Source sourceOf(Object req, String from) throws Exception {
        Object stream = req.getClass().getMethod("getStream").invoke(req);
        if (stream == null) return null;
        byte[] response = (byte[]) stream.getClass().getMethod("streamingData").invoke(stream);
        Object client = stream.getClass().getMethod("client").invoke(stream);
        String ua = null;
        try {
            ua = (String) client.getClass().getField("userAgent").get(client);
        } catch (Throwable ignored) {
        }
        boolean signedIn = false;
        try {
            signedIn = (boolean) stream.getClass().getMethod("signedIn").invoke(stream);
        } catch (Throwable ignored) {
        }
        return response == null ? null : new Source(response, ua == null || ua.isEmpty() ? USER_AGENT : ua, from + " " + client, client, "download".equals(from), signedIn);
    }

    /** The player response of a song from Morphe's download clients, or null. */
    static byte[] playerResponse(String videoId) throws Exception {
        Source s = source(videoId);
        return s == null ? null : s.response;
    }

    private static Source downloadClients(String videoId) throws Exception {
        Class<?> request = Class.forName("app.morphe.extension.shared.spoof.requests.StreamingDataRequest");
        Class<?> clientType = Class.forName("app.morphe.extension.shared.spoof.ClientType");
        long asked = System.nanoTime();
        List<Object> clients = new ArrayList<>();
        for (String name : CLIENTS) {
            for (Object c : clientType.getEnumConstants()) {
                if (((Enum<?>) c).name().equals(name)) clients.add(c);
            }
        }
        if (clients.isEmpty()) throw new IOException("no download clients");
        Object req = request.getMethod("fetchRequestForDownload", String.class, List.class, clientType)
                .invoke(null, videoId, clients, clients.get(0));
        Source s = sourceOf(req, "download");
        if (s != null) s.asked = asked;
        return s;
    }

    /**
     * YouTube's loudnessDb for the song (its audio format's field 47, a float: Poker Face 6.69; field
     * 53 is the perceptual one, 14 dB under it), as YouTube's player normalises with it: a cut of
     * that many dB when it is positive (offset-map.md, Level). Kept beside YouTube's copy when it
     * is fetched; asked for when that copy came from an earlier run. NaN when not known.
     */
    public static double loudnessDb(android.content.Context c, String videoId) {
        return known(c, videoId)[0];
    }

    /** YouTube's audio bitrate for the song (kbps, its best audio format, as kept with loudnessDb); 0 when not known. */
    public static double kbps(android.content.Context c, String videoId) {
        double k = known(c, videoId)[1];
        return Double.isNaN(k) ? 0 : k;
    }

    /** {loudnessDb, kbps} kept beside YouTube's copy, or asked for; NaN when not known. */
    private static double[] known(android.content.Context c, String videoId) {
        double[] out = {Double.NaN, Double.NaN};
        if (!plainId(videoId)) return out;
        File f = new File(c.getCacheDir(), "automix/loudness/" + videoId);
        try {
            if (f.exists()) {
                String[] t = kept(f);
                out[0] = Double.parseDouble(t[0]);
                if (t.length > 1) out[1] = Double.parseDouble(t[1]);
                if (t.length > 1) return out;
            }
            byte[] r = playerResponse(videoId);
            Pick p = r == null ? null : best(r);
            if (p == null) return out;
            saveLoudness(new File(c.getCacheDir(), "automix/dl"), videoId, p);
            if (!Double.isNaN(p.loudnessDb)) out[0] = p.loudnessDb;   // else the kept one, as saveLoudness keeps it
            out[1] = p.kbps;
        } catch (Throwable t) {
            Log.w(TAG, videoId + ": loudnessDb not read: " + t);
        }
        return out;
    }

    /** A kept file's words: loudnessDb, then kbps (an older file has none). */
    private static String[] kept(File f) throws IOException {
        return f.length() == 0 ? new String[]{"NaN"} : new String(java.nio.file.Files.readAllBytes(f.toPath()), java.nio.charset.StandardCharsets.UTF_8).trim().split(" ");
    }

    /** Kept without a loudness too ("NaN 128.0"), so the song is not asked for again each time. */
    static void saveLoudness(File dlDir, String videoId, Pick p) {
        double db = p.loudnessDb;
        File d = new File(dlDir.getParentFile(), "loudness");
        if (Double.isNaN(db)) {
            // an answer without the value doesn't wipe one kept from an answer that had it
            try {
                File had = new File(d, videoId);
                if (had.exists()) db = Double.parseDouble(kept(had)[0]);
            } catch (IOException | NumberFormatException ignored) {
            }
        }
        //noinspection ResultOfMethodCallIgnored
        d.mkdirs();
        File tmp = new File(d, videoId + ".part");
        try {
            try (FileOutputStream os = new FileOutputStream(tmp)) {
                os.write((db + " " + p.kbps).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            }
            if (!tmp.renameTo(new File(d, videoId))) throw new IOException("not renamed");
        } catch (IOException e) {
            Log.w(TAG, videoId + ": loudnessDb not kept: " + e);
        }
    }

    private static double floatField(ProtoWire w, int number) {
        ProtoWire.Field f = w.first(number);
        if (f == null || f.wireType != 5 || f.data == null || f.data.length != 4) return Double.NaN;
        return java.nio.ByteBuffer.wrap(f.data).order(java.nio.ByteOrder.LITTLE_ENDIAN).getFloat();
    }

    /** The audio format with the highest bitrate that has a plain url and a length, or null. */
    static Pick best(byte[] playerResponse) {
        Pick best = null;
        long bestRate = -1;
        for (ProtoWire.Field f : new ProtoWire(playerResponse).message(4).all(3)) {
            ProtoWire format = new ProtoWire(f.data);
            String mime = format.string(5);
            String url = format.string(2);
            long length = format.varint(12, 0);
            if (!mime.startsWith("audio/") || url.isEmpty() || length <= 0) continue;
            long rate = format.varint(6, 0);
            if (rate > bestRate) {
                bestRate = rate;
                best = new Pick((int) format.varint(1, 0), url, mime, length);
                best.loudnessDb = floatField(format, 47);
                best.kbps = rate / 1000.0;
            }
        }
        return best;
    }

    /** YouTube's ids are letters, digits, - and _: anything else is not put in a file path. */
    private static boolean plainId(String videoId) {
        return videoId != null && videoId.matches("[A-Za-z0-9_-]+");
    }

    /** Visitor ids tried for one song: about one new id in four is refused, so a second can be too. */
    private static final int MAX_IDS = 3;

    /** googlevideo refused a range (403). */
    static final class Refused extends IOException {
        Refused(String message) {
            super(message);
        }
    }

    /**
     * Fetches the song's best audio into {@code dir}; throws when no stream is found or a range fails.
     * A download client's links refused (403) are asked for again with a new visitor id, MAX_IDS in all: YouTube
     * serves some signed-out visitor ids only the first 1 MB of a file, about a minute of the song,
     * and refuses every range after it, whatever the request carries (user agent, range in the url,
     * cpn, a PoToken); a new visitor id's links give the whole file (emulator, 2026-12-11, visionOS
     * 1.02 and 1.03 alike).
     */
    public static File download(File dir, String videoId) throws Exception {
        if (!plainId(videoId)) throw new IOException("not a video id: " + videoId);
        Source source = source(videoId);
        if (source == null) throw new IOException("no stream for " + videoId);
        int ids = source.downloadClient ? 1 : 0;
        while (true) {
            try {
                return fetch(dir, videoId, source);
            } catch (Refused e) {
                // a playback stream refused (its address gone stale): the download clients' (audit B1-3);
                // a download client's: again with a new visitor id
                if (source.downloadClient && (!discardVisitorId(source) || ids >= MAX_IDS)) throw e;
                Log.i(TAG, videoId + ": " + e.getMessage() + " from " + source.from
                        + (source.downloadClient ? ", asking again with a new visitor id" : ", asking the download clients"));
                source = downloadClients(videoId);
                if (source == null) throw new IOException("no stream for " + videoId);
                ids++;
            }
        }
    }

    /** When each client's visitor id was last dropped (nanoTime), by client and signed in or out. */
    private static final java.util.Map<String, Long> discarded = new java.util.HashMap<>();

    /** Whether the id [source] was asked with is gone already: another song's refusal dropped it since. */
    static boolean droppedSince(Long dropped, long asked) {
        return dropped != null && dropped - asked > 0;
    }

    /**
     * Morphe's visitor id of the source's client (signed in or out) is dropped: the next request gets a
     * new one. Not when another song dropped it since the source was asked for: the one there now is new.
     */
    private static synchronized boolean discardVisitorId(Source source) {
        String key = source.client + " " + source.signedIn;
        if (droppedSince(discarded.get(key), source.asked)) return true;
        try {
            Class<?> clientType = Class.forName("app.morphe.extension.shared.spoof.ClientType");
            Class.forName("app.morphe.extension.shared.spoof.requests.VisitorIdRequester")
                    .getMethod("discardVisitorId", clientType, boolean.class).invoke(null, source.client, source.signedIn);
            discarded.put(key, System.nanoTime());
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "visitor id not discarded: " + t);
            return false;
        }
    }

    private static File fetch(File dir, String videoId, Source source) throws Exception {
        Pick pick = best(source.response);
        if (pick == null) throw new IOException("no audio format for " + videoId);
        Log.i(TAG, videoId + ": itag=" + pick.itag + " " + pick.mime + " length=" + pick.length + " from " + source.from);
        saveLoudness(dir, videoId, pick);
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();
        File out = new File(dir, videoId + (pick.mime.contains("mp4") ? ".m4a" : ".webm"));
        // written aside and renamed once whole: a reader never sees a part, two writers never share one (audit B1-4)
        File part = new File(dir, out.getName() + "." + Thread.currentThread().getId() + ".part");
        byte[] buffer = new byte[64 * 1024];
        try (FileOutputStream os = new FileOutputStream(part)) {
            String url = pick.url;
            long got = 0;
            for (long start = 0; start < pick.length; start += RANGE) {
                long end = Math.min(pick.length, start + RANGE) - 1;
                HttpURLConnection conn = null;
                int code = -1;
                // googlevideo sometimes answers 302 to another server; the connection in YT's process
                // doesn't follow it (phone, 2026-11-18: every analysis of a song failed on it). Followed
                // here, and the new address kept for the remaining ranges.
                for (int hop = 0; hop <= 5; hop++) {
                    conn = (HttpURLConnection) new URL(url).openConnection();
                    conn.setInstanceFollowRedirects(false);
                    conn.setConnectTimeout(15_000);
                    conn.setReadTimeout(30_000);
                    conn.setRequestProperty("User-Agent", source.userAgent);
                    conn.setRequestProperty("Referer", "https://music.youtube.com/");
                    conn.setRequestProperty("Range", "bytes=" + start + "-" + end);
                    try {
                        code = conn.getResponseCode();
                    } catch (IOException e) {
                        conn.disconnect();
                        throw e;
                    }
                    String to = code / 100 == 3 ? conn.getHeaderField("Location") : null;
                    if (to == null || hop == 5) break;
                    conn.disconnect();
                    url = new URL(new URL(url), to).toString();
                    // the host only: the address carries the stream's signature
                    Log.i(TAG, videoId + ": HTTP " + code + " at byte " + start + ", followed to " + new URL(url).getHost());
                }
                try {
                    // a 200 is the whole file: the same bytes only when this one range is all of it
                    boolean whole = code == HttpURLConnection.HTTP_OK && start == 0;
                    if (code != HttpURLConnection.HTTP_PARTIAL && !whole) {
                        String m = "range " + start + "-" + end + ": HTTP " + code;
                        throw code == HttpURLConnection.HTTP_FORBIDDEN ? new Refused(m) : new IOException(m);
                    }
                    try (InputStream in = conn.getInputStream()) {
                        int n;
                        while ((n = in.read(buffer)) > 0) {
                            os.write(buffer, 0, n);
                            got += n;
                        }
                    }
                } finally {
                    conn.disconnect();
                }
            }
            // one long answer can end early (a dropped connection): a short file is no song
            if (got != pick.length) throw new IOException("got " + got + " of " + pick.length + " bytes");
        } catch (Exception e) {
            //noinspection ResultOfMethodCallIgnored
            part.delete();
            throw e;
        }
        if (!part.renameTo(out)) {
            //noinspection ResultOfMethodCallIgnored
            out.delete();
            if (!part.renameTo(out)) {
                //noinspection ResultOfMethodCallIgnored
                part.delete();
                throw new IOException("not saved as " + out.getName());
            }
        }
        return out;
    }
}
